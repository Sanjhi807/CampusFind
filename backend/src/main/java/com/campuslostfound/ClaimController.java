
package com.campuslostfound;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    @PostMapping
    public ResponseEntity<Map<String, Object>> submitClaim(
            @RequestBody Map<String, Object> request) {

        Map<String, Object> response = new LinkedHashMap<>();

        Object foundIdValue = request.get("foundId");
        Object userIdValue = request.get("userId");
        Object ownershipProofValue = request.get("ownershipProof");

        if (foundIdValue == null || userIdValue == null) {
            response.put("error",
                    "foundId and userId are required.");
            return ResponseEntity.badRequest().body(response);
        }

        int foundId;
        int userId;

        try {
            foundId = Integer.parseInt(foundIdValue.toString());
            userId = Integer.parseInt(userIdValue.toString());
        } catch (NumberFormatException e) {
            response.put("error",
                    "foundId and userId must be valid integers.");
            return ResponseEntity.badRequest().body(response);
        }

        String ownershipProof = ownershipProofValue == null
                ? null
                : ownershipProofValue.toString().trim();

        if (foundId <= 0 || userId <= 0) {
            response.put("error",
                    "foundId and userId must be positive.");
            return ResponseEntity.badRequest().body(response);
        }

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                String foundQuery =
        "SELECT Status, Item_name, User_id " +
        "FROM found_item " +
        "WHERE Found_id = ? FOR UPDATE";

                String itemStatus;
                String itemName;
int foundReporterId;

                try (PreparedStatement statement =
                             connection.prepareStatement(foundQuery)) {

                    statement.setInt(1, foundId);

                    try (ResultSet rs = statement.executeQuery()) {
                        if (!rs.next()) {
                            connection.rollback();
                            response.put("error",
                                    "Found item not found.");
                            return ResponseEntity.status(
                                    HttpStatus.NOT_FOUND).body(response);
                        }

                        itemStatus = rs.getString("Status");
                        itemName = rs.getString("Item_name");
foundReporterId = rs.getInt("User_id");
                    }
                }

                if (itemStatus == null
                        || itemStatus.equalsIgnoreCase("Closed")) {
                    connection.rollback();
                    response.put("error",
                            "This found item is not available for claims.");
                    return ResponseEntity.badRequest().body(response);
                }

                String userQuery =
                        "SELECT User_id FROM `user` WHERE User_id = ?";

                try (PreparedStatement statement =
                             connection.prepareStatement(userQuery)) {

                    statement.setInt(1, userId);

                    try (ResultSet rs = statement.executeQuery()) {
                        if (!rs.next()) {
                            connection.rollback();
                            response.put("error", "User not found.");
                            return ResponseEntity.badRequest()
                                    .body(response);
                        }
                    }
                }
                String matchQuery =
        "SELECT COUNT(*) " +
        "FROM item_match im " +
        "JOIN lost_item l ON im.Lost_id = l.Lost_id " +
        "WHERE im.Found_id = ? " +
        "AND im.Match_status IN ('Potential', 'Matched') " +
        "AND LOWER(TRIM(l.Status)) <> 'closed'";

                try (PreparedStatement statement =
                             connection.prepareStatement(matchQuery)) {

                    statement.setInt(1, foundId);

                    try (ResultSet rs = statement.executeQuery()) {
                        rs.next();

                        if (rs.getInt(1) == 0) {
                            connection.rollback();
                            response.put("error",
                                    "This item has no eligible potential match.");
                            return ResponseEntity.badRequest()
                                    .body(response);
                        }
                    }
                }

                String existingClaimQuery =
                        "SELECT Claim_id FROM claim " +
                        "WHERE Found_id = ? AND User_id = ? " +
                        "AND Claim_status IN " +
                        "('Pending', 'Verified', 'Approved') " +
                        "LIMIT 1";

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     existingClaimQuery)) {

                    statement.setInt(1, foundId);
                    statement.setInt(2, userId);

                    try (ResultSet rs = statement.executeQuery()) {
                        if (rs.next()) {
                            connection.rollback();
                            response.put("error",
                                    "You already have an active claim " +
                                    "for this item.");
                            response.put("claimId", rs.getInt("Claim_id"));
                            return ResponseEntity.status(
                                    HttpStatus.CONFLICT).body(response);
                        }
                    }
                }

                String insertQuery =
                        "INSERT INTO claim " +
                        "(Claim_date, Ownership_proof, Claim_status, " +
                        "User_id, Found_id) " +
                        "VALUES (CURDATE(), ?, 'Pending', ?, ?)";

                int claimId;

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     insertQuery,
                                     Statement.RETURN_GENERATED_KEYS)) {

                    if (ownershipProof == null
                            || ownershipProof.isEmpty()) {
                        statement.setNull(1,
                                java.sql.Types.VARCHAR);
                    } else {
                        statement.setString(1, ownershipProof);
                    }

                    statement.setInt(2, userId);
                    statement.setInt(3, foundId);

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                                "Claim was not inserted.");
                    }

                    try (ResultSet keys =
                                 statement.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException(
                                    "Claim ID was not generated.");
                        }

                        claimId = keys.getInt(1);
                    }
                }
                
String submittedMessage =
        "A claim has been submitted for found item: " +
        itemName + ". Claim ID: " + claimId +
        ". Please arrange claim verification.";

String confirmationMessage =
        "Your claim (ID: " + claimId + ") for " +
        itemName +
        " has been submitted successfully. Status: Pending.";

String notificationQuery =
        "INSERT INTO notification " +
        "(Notification_type, Message, Notification_date, " +
        "Is_read, User_id) " +
        "VALUES (?, ?, CURDATE(), 'No', ?)";

try (PreparedStatement notificationStatement =
             connection.prepareStatement(notificationQuery)) {

    // Notify the person who reported the found item.
    notificationStatement.setString(1, "Claim Submitted");
    notificationStatement.setString(2, submittedMessage);
    notificationStatement.setInt(3, foundReporterId);
    notificationStatement.executeUpdate();

    // Confirm the claim to the claimant.
    notificationStatement.setString(1, "Claim Confirmation");
    notificationStatement.setString(2, confirmationMessage);
    notificationStatement.setInt(3, userId);
    notificationStatement.executeUpdate();
}

connection.commit();

                response.put("message",
                        "Claim submitted successfully.");
                response.put("claimId", claimId);
                response.put("foundId", foundId);
                response.put("userId", userId);
                response.put("claimStatus", "Pending");

                return ResponseEntity.status(HttpStatus.CREATED)
                        .body(response);

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException | RuntimeException e) {
            response.put("error",
                    "Unable to submit claim. Please check the server logs.");
            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    
@GetMapping
public ResponseEntity<?> getClaims() {

    String query =
            "SELECT c.Claim_id, c.Claim_date, c.Ownership_proof, " +
            "c.Claim_status, c.User_id, c.Found_id, " +
            "f.Item_name " +
            "FROM claim c " +
            "INNER JOIN found_item f ON c.Found_id = f.Found_id " +
            "ORDER BY c.Claim_id DESC";

    try (Connection connection =
                 DatabaseConnection.getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(query);
         ResultSet rs = statement.executeQuery()) {

        java.util.List<Map<String, Object>> claims =
                new java.util.ArrayList<>();

        while (rs.next()) {
            Map<String, Object> claim = new LinkedHashMap<>();

            claim.put("claimId", rs.getInt("Claim_id"));
            claim.put("claimDate",
                    rs.getDate("Claim_date").toString());
            claim.put("ownershipProof",
                    rs.getString("Ownership_proof"));
            claim.put("claimStatus",
                    rs.getString("Claim_status"));
            claim.put("userId", rs.getInt("User_id"));
            claim.put("foundId", rs.getInt("Found_id"));
            claim.put("itemName", rs.getString("Item_name"));

            claims.add(claim);
        }

        return ResponseEntity.ok(claims);

    } catch (SQLException e) {
        Map<String, String> error = new LinkedHashMap<>();
        error.put("error", "Unable to retrieve claims.");
        return ResponseEntity.status(
                HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}

}
