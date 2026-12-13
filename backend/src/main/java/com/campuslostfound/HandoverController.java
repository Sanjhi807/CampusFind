
package com.campuslostfound;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/handovers")
public class HandoverController {

    @PostMapping
    public ResponseEntity<?> recordHandover(
            @RequestBody HandoverRequest request) {

        if (request.claimId == null || request.claimId <= 0
                || request.userId == null || request.userId <= 0) {
            return ResponseEntity.badRequest()
                    .body("Valid claimId and staff userId are required.");
        }

        if (request.handoverLocation == null
                || request.handoverLocation.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Handover location is required.");
        }

        String location = request.handoverLocation.trim();

        if (location.length() > 30) {
            return ResponseEntity.badRequest()
                    .body("Handover location must not exceed 30 characters.");
        }

        String remarks = request.remarks == null
                ? null : request.remarks.trim();

        if (remarks != null && remarks.isEmpty()) {
            remarks = null;
        }

        if (remarks != null && remarks.length() > 255) {
            return ResponseEntity.badRequest()
                    .body("Remarks must not exceed 255 characters.");
        }

        Connection connection = null;

        try {
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false);

            // 1. Confirm the user is a staff member.
            String staffSql =
                    "SELECT Name FROM `user` " +
                    "WHERE User_id = ? AND User_type = 'Staff'";

            String staffName;

            try (PreparedStatement ps =
                         connection.prepareStatement(staffSql)) {

                ps.setInt(1, request.userId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        connection.rollback();
                        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body("Only Staff users can record handovers.");
                    }

                    staffName = rs.getString("Name");
                }
            }

            // 2. Lock the claim and retrieve its current status.
            String claimSql =
                    "SELECT Claim_status, User_id, Found_id " +
                    "FROM claim WHERE Claim_id = ? FOR UPDATE";

            String claimStatus;
            int claimantId;
            int foundId;

            try (PreparedStatement ps =
                         connection.prepareStatement(claimSql)) {

                ps.setInt(1, request.claimId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        connection.rollback();
                        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body("Claim not found.");
                    }

                    claimStatus = rs.getString("Claim_status");
                    claimantId = rs.getInt("User_id");
                    foundId = rs.getInt("Found_id");
                }
            }

            if (!"Verified".equalsIgnoreCase(claimStatus)) {
                connection.rollback();
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Only Verified claims can be handed over. " +
                              "Current claim status: " + claimStatus);
            }

            // 3. Lock the found item and check its status.
            String itemSql =
                    "SELECT Status, Item_name FROM found_item " +
                    "WHERE Found_id = ? FOR UPDATE";

            String itemStatus;
            String itemName;

            try (PreparedStatement ps =
                         connection.prepareStatement(itemSql)) {

                ps.setInt(1, foundId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        connection.rollback();
                        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body("Found item not found.");
                    }

                    itemStatus = rs.getString("Status");
                    itemName = rs.getString("Item_name");
                }
            }
            
if (!"Found".equalsIgnoreCase(itemStatus)) {
    connection.rollback();
    return ResponseEntity.status(HttpStatus.CONFLICT)
            .body("Only items with status Found can be handed over. "
                    + "Current item status: " + itemStatus);
}


            // 4. Insert the handover record.
            String insertSql =
                    "INSERT INTO handover " +
                    "(Handover_date, Handover_location, Remarks, Claim_id, User_id) " +
                    "VALUES (CURDATE(), ?, ?, ?, ?)";

            int handoverId;

            try (PreparedStatement ps =
                         connection.prepareStatement(
                                 insertSql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, location);

                if (remarks == null) {
                    ps.setNull(2, Types.VARCHAR);
                } else {
                    ps.setString(2, remarks);
                }

                ps.setInt(3, request.claimId);
                ps.setInt(4, request.userId);

                if (ps.executeUpdate() != 1) {
                    connection.rollback();
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("Handover record could not be created.");
                }

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        connection.rollback();
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body("Handover ID could not be generated.");
                    }

                    handoverId = keys.getInt(1);
                }
            }

            // 5. Close the found item.
            String updateItemSql =
                    "UPDATE found_item SET Status = 'Closed' " +
                    "WHERE Found_id = ?";

            try (PreparedStatement ps =
                         connection.prepareStatement(updateItemSql)) {

                ps.setInt(1, foundId);

                if (ps.executeUpdate() != 1) {
                    connection.rollback();
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("Found item status could not be updated.");
                }
            }
            // 5.1. Close the corresponding lost item.
String updateLostItemSql =
        "UPDATE lost_item l " +
        "JOIN item_match im ON l.Lost_id = im.Lost_id " +
        "SET l.Status = 'Closed' " +
        "WHERE im.Found_id = ? " +
        "AND im.Match_status IN ('Potential', 'Matched')";

try (PreparedStatement ps =
             connection.prepareStatement(updateLostItemSql)) {

    ps.setInt(1, foundId);

    if (ps.executeUpdate() < 1) {
        connection.rollback();
        return ResponseEntity.status(
                HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Corresponding lost item status could not be updated.");
    }
}
            
            // 5.2. Mark the claim as completed after handover.
            String updateClaimSql =
                    "UPDATE claim SET Claim_status = 'Completed' " +
                    "WHERE Claim_id = ? AND Claim_status = 'Verified'";

            try (PreparedStatement ps =
                         connection.prepareStatement(updateClaimSql)) {

                ps.setInt(1, request.claimId);

                if (ps.executeUpdate() != 1) {
                    connection.rollback();
                    return ResponseEntity.status(
                            HttpStatus.CONFLICT)
                            .body("Claim status could not be updated to Completed.");
                }
            }


            // 6. Notify the claimant.
            String message =
                    "Your claim (ID: " + request.claimId +
                    ") for " + itemName +
                    " has been handed over successfully. " +
                    "Handover location: " + location + ".";

            String notificationSql =
                    "INSERT INTO notification " +
                    "(Notification_type, Message, Notification_date, Is_read, User_id) " +
                    "VALUES ('Handover Successful', ?, CURDATE(), 'No', ?)";

            try (PreparedStatement ps =
                         connection.prepareStatement(notificationSql)) {

                ps.setString(1, message);
                ps.setInt(2, claimantId);

                if (ps.executeUpdate() != 1) {
                    connection.rollback();
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("Handover notification could not be created.");
                }
            }

            // 7. Commit all changes together.
            connection.commit();

            return ResponseEntity.ok(new HandoverResponse(
                    "Handover recorded successfully.",
                    handoverId,
                    request.claimId,
                    foundId,
                    claimantId,
                    request.userId,
                    staffName,
                    location,
                    "Closed"
            ));

        } catch (SQLIntegrityConstraintViolationException e) {
            rollback(connection);

            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("A handover already exists for this claim.");

        } catch (SQLException e) {
            rollback(connection);
            e.printStackTrace();

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Database error while recording handover.");

        } finally {
            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                    connection.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
    
    @GetMapping
    public ResponseEntity<?> getAllHandovers() {

        String sql =
                "SELECT h.Handover_id, h.Handover_date, " +
                "h.Handover_location, h.Remarks, h.Claim_id, " +
                "h.User_id AS Staff_User_ID, staff.Name AS Staff_Name, " +
                "c.User_id AS Claimant_User_ID, " +
                "f.Found_id, f.Item_name, f.Status AS Item_Status " +
                "FROM handover h " +
                "JOIN claim c ON h.Claim_id = c.Claim_id " +
                "JOIN found_item f ON c.Found_id = f.Found_id " +
                "JOIN `user` staff ON h.User_id = staff.User_id " +
                "ORDER BY h.Handover_date DESC, h.Handover_id DESC";

        List<Map<String, Object>> handovers = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> handover = new LinkedHashMap<>();

                handover.put("handoverId", rs.getInt("Handover_id"));
                handover.put("handoverDate",
                        rs.getDate("Handover_date").toString());
                handover.put("handoverLocation",
                        rs.getString("Handover_location"));
                handover.put("remarks", rs.getString("Remarks"));
                handover.put("claimId", rs.getInt("Claim_id"));
                handover.put("staffUserId", rs.getInt("Staff_User_ID"));
                handover.put("staffName", rs.getString("Staff_Name"));
                handover.put("claimantUserId",
                        rs.getInt("Claimant_User_ID"));
                handover.put("foundId", rs.getInt("Found_id"));
                handover.put("itemName", rs.getString("Item_name"));
                handover.put("itemStatus", rs.getString("Item_Status"));

                handovers.add(handover);
            }

            return ResponseEntity.ok(handovers);

        } catch (SQLException e) {
            e.printStackTrace();

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Database error while retrieving handover history.");
        }
    }


    private void rollback(Connection connection) {
        if (connection != null) {
            try {
                connection.rollback();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static class HandoverRequest {
        public Integer claimId;
        public Integer userId;
        public String handoverLocation;
        public String remarks;
    }

    public static class HandoverResponse {
        public String message;
        public int handoverId;
        public int claimId;
        public int foundId;
        public int claimantId;
        public int recordedBy;
        public String staffName;
        public String handoverLocation;
        public String itemStatus;

        public HandoverResponse(
                String message,
                int handoverId,
                int claimId,
                int foundId,
                int claimantId,
                int recordedBy,
                String staffName,
                String handoverLocation,
                String itemStatus) {

            this.message = message;
            this.handoverId = handoverId;
            this.claimId = claimId;
            this.foundId = foundId;
            this.claimantId = claimantId;
            this.recordedBy = recordedBy;
            this.staffName = staffName;
            this.handoverLocation = handoverLocation;
            this.itemStatus = itemStatus;
        }
    }
}
