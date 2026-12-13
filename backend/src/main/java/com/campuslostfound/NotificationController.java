
package com.campuslostfound;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final JdbcTemplate jdbcTemplate;

    public NotificationController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Get all notifications for a particular user
    @GetMapping("/user/{userId}")
    public List<Map<String, Object>> getNotificationsByUser(
            @PathVariable int userId) {

        if (userId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User ID must be a positive number."
            );
        }

        String userSql =
                "SELECT COUNT(*) FROM `user` WHERE User_id = ?";

        Integer userCount = jdbcTemplate.queryForObject(
                userSql,
                Integer.class,
                userId
        );

        if (userCount == null || userCount == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found."
            );
        }

        String sql = """
                SELECT
                    Notification_id AS notificationId,
                    Notification_type AS notificationType,
                    Message AS message,
                    Notification_date AS notificationDate,
                    Is_read AS isRead,
                    User_id AS userId
                FROM notification
                WHERE User_id = ?
                ORDER BY Notification_date DESC, Notification_id DESC
                """;

        return jdbcTemplate.queryForList(sql, userId);
    }
    
    // Mark a user's notification as read
    @PutMapping("/{notificationId}/read")
    public Map<String, Object> markNotificationAsRead(
            @PathVariable int notificationId,
            @RequestParam int userId) {

        if (notificationId <= 0 || userId <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Notification ID and User ID must be positive numbers."
            );
        }

        String checkSql = """
                SELECT COUNT(*)
                FROM notification
                WHERE Notification_id = ? AND User_id = ?
                """;

        Integer count = jdbcTemplate.queryForObject(
                checkSql,
                Integer.class,
                notificationId,
                userId
        );

        if (count == null || count == 0) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Notification not found for this user."
            );
        }

        String updateSql = """
                UPDATE notification
                SET Is_read = 'Yes'
                WHERE Notification_id = ? AND User_id = ?
                """;

        jdbcTemplate.update(updateSql, notificationId, userId);

        return Map.of(
                "message", "Notification marked as read.",
                "notificationId", notificationId,
                "isRead", "Yes"
        );
    }
}
