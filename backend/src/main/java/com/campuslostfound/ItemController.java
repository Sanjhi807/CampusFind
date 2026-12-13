package com.campuslostfound;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/items")
public class ItemController {

    


        
@GetMapping("/lost")
public List<Map<String, Object>> getLostItems() throws Exception {

    List<Map<String, Object>> items = new ArrayList<>();

    String query =
            "SELECT Lost_id, Item_name, Color, Description, " +
            "Lost_date, Status " +
            "FROM lost_item " +
            "WHERE LOWER(TRIM(Status)) = 'lost' " +
            "ORDER BY Lost_id DESC";

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(query);
         ResultSet resultSet = statement.executeQuery()) {

        while (resultSet.next()) {
            Map<String, Object> item = new LinkedHashMap<>();

            item.put("lostId", resultSet.getInt("Lost_id"));
            item.put("itemName", resultSet.getString("Item_name"));
            item.put("color", resultSet.getString("Color"));
            item.put("description", resultSet.getString("Description"));
            item.put("dateLost", resultSet.getObject("Lost_date"));
            item.put("status", resultSet.getString("Status"));

            items.add(item);
        }
    }


        return items;
    }
   @GetMapping("/history/lost")
public List<Map<String, Object>> getLostItemHistory() throws Exception {

    List<Map<String, Object>> items = new ArrayList<>();

    String query =
            "SELECT Lost_id, Item_name, Color, Description, " +
            "Lost_date, Status " +
            "FROM lost_item " +
            "ORDER BY Lost_id DESC";

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(query);
         ResultSet resultSet = statement.executeQuery()) {

        while (resultSet.next()) {
            Map<String, Object> item = new LinkedHashMap<>();

            item.put("lostId", resultSet.getInt("Lost_id"));
            item.put("itemName", resultSet.getString("Item_name"));
            item.put("color", resultSet.getString("Color"));
            item.put("description", resultSet.getString("Description"));
            item.put("dateLost", resultSet.getObject("Lost_date"));
            item.put("status", resultSet.getString("Status"));

            items.add(item);
        }
    }

    return items;
}


    @PostMapping("/lost")
    public ResponseEntity<Map<String, Object>> addLostItem(
            @RequestBody Map<String, Object> request) {

        Map<String, Object> response = new LinkedHashMap<>();

        try {
            String itemName = String.valueOf(
                    request.getOrDefault("itemName", "")).trim();

            if (itemName.isEmpty() || itemName.length() > 100) {
                response.put("error",
                        "Item name is required and must be at most 100 characters.");

                return ResponseEntity.badRequest().body(response);
            }

            String description = (String) request.get("description");
            String color = (String) request.get("color");
            String identifyingMark =
                    (String) request.get("identifyingMark");

            LocalDate lostDate =
                    LocalDate.parse(String.valueOf(request.get("dateLost")));

            int categoryId =
                    Integer.parseInt(String.valueOf(request.get("categoryId")));

            int locationId =
                    Integer.parseInt(String.valueOf(request.get("locationId")));

            // Temporary reporter account until login is implemented.
            int userId = 1;

            String query =
                    "INSERT INTO lost_item " +
                    "(Item_name, Description, Lost_date, Color, " +
                    "Identifying_Mark, Status, User_id, Category_id, Location_id) " +
                    "VALUES (?, ?, ?, ?, ?, 'Lost', ?, ?, ?)";

            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         query, Statement.RETURN_GENERATED_KEYS)) {

                statement.setString(1, itemName);
                statement.setString(2, description);
                statement.setDate(3,
                        java.sql.Date.valueOf(lostDate));
                statement.setString(4, color);
                statement.setString(5, identifyingMark);
                statement.setInt(6, userId);
                statement.setInt(7, categoryId);
                statement.setInt(8, locationId);

                int rowsInserted = statement.executeUpdate();

                if (rowsInserted != 1) {
                    throw new IllegalStateException(
                            "The lost item could not be saved.");
                }

                try (ResultSet keys = statement.getGeneratedKeys()) {

                    if (!keys.next()) {
                        throw new IllegalStateException(
                                "The item was saved but its ID was not returned.");
                    }

                    int lostId = keys.getInt(1);

                    response.put("message",
                            "Lost item reported successfully.");
                    response.put("lostId", lostId);
                    response.put("itemName", itemName);

                    // Check for matching found items.
                    checkPotentialMatches(connection, "LOST", lostId);
                }
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (IllegalArgumentException exception) {

            response.put("error",
                    "Please provide a valid date and valid category and location IDs.");

            return ResponseEntity.badRequest().body(response);

        } catch (Exception exception) {

            exception.printStackTrace();

            response.put("error",
                    "Unable to save the lost item. Check the server terminal.");

            return ResponseEntity.status(
                    HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    private void checkPotentialMatches(
            Connection connection,
            String itemType,
            int itemId) throws java.sql.SQLException {

        String query =
                "SELECT l.Lost_id, l.Item_name, l.Color, " +
                "l.User_id AS Lost_User_id, f.Found_id " +
                "FROM lost_item l " +
                "JOIN found_item f " +
                "ON LOWER(TRIM(l.Item_name)) = LOWER(TRIM(f.Item_name)) " +
                "AND LOWER(TRIM(l.Color)) = LOWER(TRIM(f.Color)) " +
                "AND l.Category_id = f.Category_id " +
                "WHERE " +
                ("LOST".equalsIgnoreCase(itemType)
                        ? "l.Lost_id = ?"
                        : "f.Found_id = ?");

        try (PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setInt(1, itemId);

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    int lostId = rs.getInt("Lost_id");
                    int foundId = rs.getInt("Found_id");
                    int lostUserId = rs.getInt("Lost_User_id");

                    String duplicateQuery =
                            "SELECT COUNT(*) FROM item_match " +
                            "WHERE Lost_id = ? AND Found_id = ?";

                    boolean alreadyRecorded;

                    try (PreparedStatement duplicateStatement =
                                 connection.prepareStatement(duplicateQuery)) {

                        duplicateStatement.setInt(1, lostId);
                        duplicateStatement.setInt(2, foundId);

                        try (ResultSet duplicateResult =
                                     duplicateStatement.executeQuery()) {

                            duplicateResult.next();

                            alreadyRecorded =
                                    duplicateResult.getInt(1) > 0;
                        }
                    }

                    if (!alreadyRecorded) {

                        String insertMatch =
                                "INSERT INTO item_match " +
                                "(Match_date, Match_score, Match_status, " +
                                "Lost_id, Found_id) " +
                                "VALUES (CURDATE(), 100.00, 'Potential', ?, ?)";

                        boolean inserted = false;

                        try (PreparedStatement matchStatement =
                                     connection.prepareStatement(insertMatch)) {

                            matchStatement.setInt(1, lostId);
                            matchStatement.setInt(2, foundId);

                            inserted =
                                    matchStatement.executeUpdate() > 0;

                        } catch (java.sql.SQLIntegrityConstraintViolationException exception) {
                        }

                        if (inserted) {

                            String message =
                                    "Potential match found for your lost item: " +
                                    rs.getString("Item_name") +
                                    " (" + rs.getString("Color") + "). " +
                                    "Found Item ID: " + foundId +
                                    ". Please submit a claim if it belongs to you.";

                            createNotification(
                                    connection,
                                    "Potential Match",
                                    message,
                                    lostUserId);
                        }

                    } 
                }
            }
        }
        
            }

    private void createNotification(
            Connection connection,
            String notificationType,
            String message,
            int userId) throws java.sql.SQLException {

        String query =
                "INSERT INTO notification " +
                "(Notification_type, Message, Notification_date, " +
                "Is_read, User_id) " +
                "VALUES (?, ?, CURDATE(), 'No', ?)";

        try (PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setString(1, notificationType);
            statement.setString(2, message);
            statement.setInt(3, userId);

            statement.executeUpdate();
        }
    }
}