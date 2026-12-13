package com.campuslostfound;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.*;

@RestController
@RequestMapping("/api/claims")
public class VerificationController {

    // POST /api/claims/{claimId}/verify
    @PostMapping("/{claimId}/verify")
    public ResponseEntity<?> verifyClaim(
            @PathVariable int claimId,
            @RequestBody VerificationRequest request) {

        if (claimId <= 0) {
            return ResponseEntity.badRequest()
                    .body("Invalid claim ID.");
        }

        if (request.userId == null || request.userId <= 0) {
            return ResponseEntity.badRequest()
                    .body("Valid staff user ID is required.");
        }

        if (request.verificationStatus == null ||
                request.verificationStatus.trim().isEmpty()) {

            return ResponseEntity.badRequest()
                    .body("Verification status is required.");
        }

        String verificationStatus =
                request.verificationStatus.trim();

        if (!verificationStatus.equalsIgnoreCase("Verified") &&
                !verificationStatus.equalsIgnoreCase("Rejected")) {

            return ResponseEntity.badRequest()
                    .body("Verification status must be Verified or Rejected.");
        }

        verificationStatus =
                verificationStatus.equalsIgnoreCase("Verified")
                        ? "Verified"
                        : "Rejected";

        Connection connection = null;

        try {
            connection = DatabaseConnection.getConnection();
            connection.setAutoCommit(false);

            // --------------------------------------------------
            // 1. Verify that the user is a Staff member
            // --------------------------------------------------
            String staffSql =
                    "SELECT User_id, Name " +
                    "FROM `user` " +
                    "WHERE User_id = ? AND User_type = 'Staff'";

            String staffName = null;

            try (PreparedStatement ps =
                         connection.prepareStatement(staffSql)) {

                ps.setInt(1, request.userId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        connection.rollback();

                        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body("Only Staff users can verify claims.");
                    }

                    staffName = rs.getString("Name");
                }
            }

            // --------------------------------------------------
            // 2. Get the claim and lock it
            // --------------------------------------------------
            String claimSql =
                    "SELECT Claim_id, Claim_status, User_id, Found_id " +
                    "FROM claim " +
                    "WHERE Claim_id = ? " +
                    "FOR UPDATE";

            int claimantId;
            int foundId;
            String claimStatus;

            try (PreparedStatement ps =
                         connection.prepareStatement(claimSql)) {

                ps.setInt(1, claimId);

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

            // --------------------------------------------------
            // 3. Only Pending claims can be verified
            // --------------------------------------------------
            if (!"Pending".equalsIgnoreCase(claimStatus)) {

                connection.rollback();

                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body("Only Pending claims can be verified. " +
                              "Current status: " + claimStatus);
            }

            // --------------------------------------------------
            // 4. Insert verification record
            // --------------------------------------------------
            String verificationSql =
                    "INSERT INTO verification " +
                    "(Verification_date, Verification_status, Remarks, Claim_id, User_id) " +
                    "VALUES (CURDATE(), ?, ?, ?, ?)";

            int verificationId;

            try (PreparedStatement ps =
                         connection.prepareStatement(
                                 verificationSql,
                                 Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, verificationStatus);

                if (request.remarks == null ||
                        request.remarks.trim().isEmpty()) {

                    ps.setNull(2, Types.VARCHAR);

                } else {

                    ps.setString(2, request.remarks.trim());
                }

                ps.setInt(3, claimId);
                ps.setInt(4, request.userId);

                int rowsInserted = ps.executeUpdate();

                if (rowsInserted != 1) {
                    connection.rollback();

                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("Verification record could not be created.");
                }

                try (ResultSet generatedKeys =
                             ps.getGeneratedKeys()) {

                    if (!generatedKeys.next()) {
                        connection.rollback();

                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body("Verification ID could not be generated.");
                    }

                    verificationId =
                            generatedKeys.getInt(1);
                }
            }

            // --------------------------------------------------
            // 5. Update claim status
            // --------------------------------------------------
            String updateClaimSql =
                    "UPDATE claim " +
                    "SET Claim_status = ? " +
                    "WHERE Claim_id = ?";

            try (PreparedStatement ps =
                         connection.prepareStatement(updateClaimSql)) {

                ps.setString(1, verificationStatus);
                ps.setInt(2, claimId);

                int rowsUpdated = ps.executeUpdate();

                if (rowsUpdated != 1) {
                    connection.rollback();

                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("Claim status could not be updated.");
                }
            }

            // --------------------------------------------------
            // 6. Create notification for claimant
            // --------------------------------------------------
            String notificationMessage;

            if ("Verified".equals(verificationStatus)) {

                notificationMessage =
                        "Your claim (ID: " + claimId +
                        ") has been verified successfully. " +
                        "Verification was completed by Staff " +
                        staffName + ".";

            } else {

                notificationMessage =
                        "Your claim (ID: " + claimId +
                        ") has been rejected. " +
                        "Verification was completed by Staff " +
                        staffName + ".";
            }

            String notificationSql =
                    "INSERT INTO notification " +
                    "(Notification_type, Message, Notification_date, Is_read, User_id) " +
                    "VALUES ('Verification Update', ?, CURDATE(), 'No', ?)";

            try (PreparedStatement ps =
                         connection.prepareStatement(notificationSql)) {

                ps.setString(1, notificationMessage);
                ps.setInt(2, claimantId);

                int rowsInserted = ps.executeUpdate();

                if (rowsInserted != 1) {
                    connection.rollback();

                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                            .body("Verification notification could not be created.");
                }
            }

            // --------------------------------------------------
            // 7. Commit everything
            // --------------------------------------------------
            connection.commit();

            return ResponseEntity.ok(new VerificationResponse(
                    "Claim verification completed successfully.",
                    claimId,
                    verificationId,
                    foundId,
                    claimantId,
                    request.userId,
                    staffName,
                    verificationStatus
            ));

        } catch (SQLException e) {

            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    rollbackException.printStackTrace();
                }
            }

            e.printStackTrace();

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Database error while verifying claim.");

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

    // ==========================================================
    // Request class
    // ==========================================================

    public static class VerificationRequest {

        public Integer userId;
        public String verificationStatus;
        public String remarks;
    }

    // ==========================================================
    // Response class
    // ==========================================================

    public static class VerificationResponse {

        public String message;
        public int claimId;
        public int verificationId;
        public int foundId;
        public int claimantId;
        public int verifiedBy;
        public String staffName;
        public String verificationStatus;

        public VerificationResponse(
                String message,
                int claimId,
                int verificationId,
                int foundId,
                int claimantId,
                int verifiedBy,
                String staffName,
                String verificationStatus) {

            this.message = message;
            this.claimId = claimId;
            this.verificationId = verificationId;
            this.foundId = foundId;
            this.claimantId = claimantId;
            this.verifiedBy = verifiedBy;
            this.staffName = staffName;
            this.verificationStatus = verificationStatus;
        }
    }
}