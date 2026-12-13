
package com.campuslostfound;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class LostFoundBackend {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        int choice;

        do {
            System.out.println();
            System.out.println("===== CAMPUS LOST & FOUND MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Lost Item");
            System.out.println("2. Add Found Item");
            System.out.println("3. View Lost Items");
            System.out.println("4. View Found Items");
            System.out.println("5. Find Matching Items");
            System.out.println("6. Submit Claim");
            System.out.println("7. Verify Claim");
            System.out.println("8. Record Handover");
            System.out.println("9. View Notifications");
            System.out.println("10. Exit");
            System.out.print("Enter your choice: ");

            if (scanner.hasNextInt()) {
    choice = scanner.nextInt();
} else {
    System.out.println("Invalid input! Please enter a number.");
    scanner.next();
    choice = 0;
}

            switch (choice) {

                case 1:
                    addLostItem(scanner);
                    break;

                case 2:
                    addFoundItem(scanner);
                    break;

                case 3:
                    viewLostItems();
                    break;

                case 4:
                    viewFoundItems();
                    break;

                case 5:
                    findMatchingItems(scanner);
                    break;

                case 6:
                    submitClaim(scanner);
                    break;

                case 7:
                    verifyClaim(scanner);
                    break;

                case 8:
                    recordHandover(scanner);
                    break;

                 case 9:
                    viewNotifications();
                    break;

                case 10:
                    System.out.println("Exiting...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 10);

        scanner.close();
    }

    public static void viewLostItems() {

        String query = "SELECT Lost_id, Item_name, Description, " +
                       "Lost_date, Color, Status " +
                       "FROM LOST_ITEM";

        try (
    Connection connection = DatabaseConnection.getConnection();
    PreparedStatement statement = connection.prepareStatement(query);
    ResultSet resultSet = statement.executeQuery()
) {

            System.out.println();
            System.out.println("----------- LOST ITEMS -----------");

            while (resultSet.next()) {

                System.out.println(
                    resultSet.getInt("Lost_id") + " | " +
                    resultSet.getString("Item_name") + " | " +
                    resultSet.getString("Description") + " | " +
                    resultSet.getDate("Lost_date") + " | " +
                    resultSet.getString("Color") + " | " +
                    resultSet.getString("Status")
                );
            }

        } catch (Exception e) {
            System.out.println("Database Operation Failed!");
            e.printStackTrace();
        }
    }

    public static void viewFoundItems() {

        String query = "SELECT Found_id, Item_name, Description, " +
                       "Found_date, Color, Status " +
                       "FROM FOUND_ITEM";

        try (
    Connection connection = DatabaseConnection.getConnection();
    PreparedStatement statement = connection.prepareStatement(query);
    ResultSet resultSet = statement.executeQuery()
) {

            System.out.println();
            System.out.println("----------- FOUND ITEMS -----------");

            while (resultSet.next()) {

                System.out.println(
                    resultSet.getInt("Found_id") + " | " +
                    resultSet.getString("Item_name") + " | " +
                    resultSet.getString("Description") + " | " +
                    resultSet.getDate("Found_date") + " | " +
                    resultSet.getString("Color") + " | " +
                    resultSet.getString("Status")
                );
            }

        } catch (Exception e) {
            System.out.println("Database Operation Failed!");
            e.printStackTrace();
        }
    }
    public static void viewNotifications() {

    String query = "SELECT Notification_id, Notification_type, " +
                   "Message, Notification_date, Is_read, User_id " +
                   "FROM NOTIFICATION";

    try (
    Connection connection = DatabaseConnection.getConnection();
    PreparedStatement statement = connection.prepareStatement(query);
    ResultSet resultSet = statement.executeQuery()
) {

        System.out.println();
        System.out.println("----------- NOTIFICATIONS -----------");

        while (resultSet.next()) {

            System.out.println(
                resultSet.getInt("Notification_id") + " | " +
                resultSet.getString("Notification_type") + " | " +
                resultSet.getString("Message") + " | " +
                resultSet.getDate("Notification_date") + " | " +
                resultSet.getString("Is_read") + " | User: " +
                resultSet.getInt("User_id")
            );
        }

    } catch (Exception e) {
        System.out.println("Database Operation Failed!");
        e.printStackTrace();
    }
}

public static void addLostItem(Scanner scanner) {

    scanner.nextLine();

    
String itemName;

while (true) {
    System.out.print("Enter Item Name: ");
    itemName = scanner.nextLine().trim();

    if (!itemName.isEmpty()) {
        break;
    }

    System.out.println("Item name cannot be blank. Please try again.");
}


    System.out.print("Enter Description: ");
    String description = scanner.nextLine();

    
String lostDate;

while (true) {
    System.out.print("Enter Lost Date (YYYY-MM-DD): ");
    lostDate = scanner.nextLine().trim();

    try {
       
java.time.LocalDate parsedDate = java.time.LocalDate.parse(
        lostDate,
        java.time.format.DateTimeFormatter.ISO_LOCAL_DATE
);

if (parsedDate.isAfter(java.time.LocalDate.now())) {
    System.out.println("Lost date cannot be in the future. Please try again.");
    continue;
}

break;

    } catch (java.time.format.DateTimeParseException e) {
        System.out.println(
                "Invalid date! Please enter a real date in YYYY-MM-DD format."
        );
    }
}


    
String color;

while (true) {
    System.out.print("Enter Color: ");
    color = scanner.nextLine().trim();

    if (!color.isEmpty()) {
        break;
    }

    System.out.println("Color cannot be blank. Please try again.");
}


    System.out.print("Enter Identifying Mark: ");
    String identifyingMark = scanner.nextLine();

    String status = "Lost";

    
System.out.print("Enter User ID: ");
while (!scanner.hasNextInt()) {
    System.out.println("Invalid input! Enter a number.");
    scanner.next();
}
int userId = scanner.nextInt();
    // Keep the rest of your existing addLostItem code here.

    try (Connection connection = DatabaseConnection.getConnection()) {
        if (!isRegisteredUser(connection, userId)) {
    System.out.println(
            "Invalid User ID. Please enter a registered user ID.");
    return;
}

        // Display available categories.
        System.out.println("\n------ AVAILABLE CATEGORIES ------");

        String categoryQuery =
                "SELECT Category_id, Category_name FROM CATEGORY";

        try (PreparedStatement ps =
                     connection.prepareStatement(categoryQuery);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("Category_id") + " - " +
                        rs.getString("Category_name"));
            }
        }

        System.out.print("Enter Category ID from the list: ");
        while (!scanner.hasNextInt()) {
            System.out.println("Invalid input! Enter a number.");
            scanner.next();
        }
        int categoryId = scanner.nextInt();
        String validateCategoryQuery =
        "SELECT Category_id FROM CATEGORY WHERE Category_id = ?";

try (PreparedStatement ps =
             connection.prepareStatement(validateCategoryQuery)) {

    ps.setInt(1, categoryId);

    try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) {
            System.out.println(
                    "Invalid Category ID. Please select an ID from the list.");
            return;
        }
    }
}

        // Display available locations.
        System.out.println("\n------ AVAILABLE LOCATIONS ------");

        String locationQuery =
                "SELECT Location_id, Location_name, Building FROM LOCATION";

        try (PreparedStatement ps =
                     connection.prepareStatement(locationQuery);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("Location_id") + " - " +
                        rs.getString("Location_name") + " (" +
                        rs.getString("Building") + ")");
            }
        }

        System.out.print("Enter Location ID from the list: ");
        while (!scanner.hasNextInt()) {
            System.out.println("Invalid input! Enter a number.");
            scanner.next();
        }
        int locationId = scanner.nextInt();
        
String validateLocationQuery =
        "SELECT Location_id FROM LOCATION WHERE Location_id = ?";

try (PreparedStatement ps =
             connection.prepareStatement(validateLocationQuery)) {

    ps.setInt(1, locationId);

    try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) {
            System.out.println(
                    "Invalid Location ID. Please select an ID from the list.");
            return;
        }
    }
}


        String insertQuery =
                "INSERT INTO LOST_ITEM " +
                "(Item_name, Description, Lost_date, Color, " +
                "Identifying_Mark, Status, User_id, Category_id, Location_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(
                insertQuery,
                java.sql.Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, itemName);
            ps.setString(2, description);
            ps.setString(3, lostDate);
            ps.setString(4, color);
            ps.setString(5, identifyingMark);
            ps.setString(6, status);
            ps.setInt(7, userId);
            ps.setInt(8, categoryId);
            ps.setInt(9, locationId);

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {
                    int generatedLostId = keys.getInt(1);

                    System.out.println(
                            "\nLost item added successfully! Generated Lost ID: " +
                            generatedLostId);

                    // Automatically check existing found items.
                    System.out.println("\nChecking for potential matches...");

                    checkPotentialMatches(
                            connection,
                            "LOST",
                            generatedLostId);
                }
            }
        }


    } catch (Exception e) {
        System.out.println("Database Operation Failed!");
        e.printStackTrace();
    }
}

public static boolean isRegisteredUser(
        Connection connection, int userId)
        throws java.sql.SQLException {

    String query = "SELECT User_id FROM `user` WHERE User_id = ?";

    try (PreparedStatement statement =
                 connection.prepareStatement(query)) {

        statement.setInt(1, userId);

        try (ResultSet result = statement.executeQuery()) {
            return result.next();
        }
    }
}


public static void addFoundItem(Scanner scanner) {

    scanner.nextLine();

    
String itemName;

while (true) {
    System.out.print("Enter Item Name: ");
    itemName = scanner.nextLine().trim();

    if (!itemName.isEmpty()) {
        break;
    }

    System.out.println("Item name cannot be blank. Please try again.");
}


    System.out.print("Enter Description: ");
    String description = scanner.nextLine();

    
String foundDate;

while (true) {
    System.out.print("Enter Found Date (YYYY-MM-DD): ");
    foundDate = scanner.nextLine().trim();

    try {
        
java.time.LocalDate parsedDate = java.time.LocalDate.parse(
        foundDate,
        java.time.format.DateTimeFormatter.ISO_LOCAL_DATE
);

if (parsedDate.isAfter(java.time.LocalDate.now())) {
    System.out.println("Found date cannot be in the future. Please try again.");
    continue;
}

break;

    } catch (java.time.format.DateTimeParseException e) {
        System.out.println(
                "Invalid date! Please enter a real date in YYYY-MM-DD format."
        );
    }
}


String color;

while (true) {
    System.out.print("Enter Color: ");
    color = scanner.nextLine().trim();

    if (!color.isEmpty()) {
        break;
    }

    System.out.println("Color cannot be blank. Please try again.");
}

    System.out.print("Enter Identifying Mark: ");
    String identifyingMark = scanner.nextLine();

    String status = "Found";

    System.out.print("Enter User ID: ");
    while (!scanner.hasNextInt()) {
        System.out.println("Invalid input! Enter a number.");
        scanner.next();
    }
    int userId = scanner.nextInt();

    try (Connection connection = DatabaseConnection.getConnection()) {
         if (!isRegisteredUser(connection, userId)) {
        System.out.println(
                "Invalid User ID. Please enter a registered user ID.");
        return;
    }

        // Display available categories.
        System.out.println("\n------ AVAILABLE CATEGORIES ------");

        String categoryQuery =
                "SELECT Category_id, Category_name FROM CATEGORY";

        try (PreparedStatement ps =
                     connection.prepareStatement(categoryQuery);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("Category_id") + " - " +
                        rs.getString("Category_name"));
            }
        }

        System.out.print("Enter Category ID from the list: ");
        while (!scanner.hasNextInt()) {
            System.out.println("Invalid input! Enter a number.");
            scanner.next();
        }
        int categoryId = scanner.nextInt();
        
String validateCategoryQuery =
        "SELECT Category_id FROM CATEGORY WHERE Category_id = ?";

try (PreparedStatement ps =
             connection.prepareStatement(validateCategoryQuery)) {

    ps.setInt(1, categoryId);

    try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) {
            System.out.println(
                    "Invalid Category ID. Please select an ID from the list.");
            return;
        }
    }
}

        // Display available locations.
        System.out.println("\n------ AVAILABLE LOCATIONS ------");

        String locationQuery =
                "SELECT Location_id, Location_name, Building FROM LOCATION";

        try (PreparedStatement ps =
                     connection.prepareStatement(locationQuery);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.println(
                        rs.getInt("Location_id") + " - " +
                        rs.getString("Location_name") + " (" +
                        rs.getString("Building") + ")");
            }
        }

        System.out.print("Enter Location ID from the list: ");
        while (!scanner.hasNextInt()) {
            System.out.println("Invalid input! Enter a number.");
            scanner.next();
        }
        int locationId = scanner.nextInt();
        
String validateLocationQuery =
        "SELECT Location_id FROM LOCATION WHERE Location_id = ?";

try (PreparedStatement ps =
             connection.prepareStatement(validateLocationQuery)) {

    ps.setInt(1, locationId);

    try (ResultSet rs = ps.executeQuery()) {
        if (!rs.next()) {
            System.out.println(
                    "Invalid Location ID. Please select an ID from the list.");
            return;
        }
    }
}


        String insertQuery =
                "INSERT INTO FOUND_ITEM " +
                "(Item_name, Description, Found_date, Color, " +
                "Identifying_Mark, Status, User_id, Category_id, Location_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(
                insertQuery,
                java.sql.Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, itemName);
            ps.setString(2, description);
            ps.setString(3, foundDate);
            ps.setString(4, color);
            ps.setString(5, identifyingMark);
            ps.setString(6, status);
            ps.setInt(7, userId);
            ps.setInt(8, categoryId);
            ps.setInt(9, locationId);

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {
                    int generatedFoundId = keys.getInt(1);

                    System.out.println(
                            "\nFound item added successfully! Generated Found ID: "
                            + generatedFoundId);

                    // Automatically check existing lost items.
                    System.out.println("\nChecking for potential matches...");

                    checkPotentialMatches(
                            connection,
                            "FOUND",
                            generatedFoundId);
                }
            }
        }

    } catch (Exception e) {
        System.out.println("Database Operation Failed!");
        e.printStackTrace();
    }
}


public static void submitClaim(Scanner scanner) {

    System.out.println("\n------ AVAILABLE MATCHED FOUND ITEMS ------");

    String availableQuery =
            "SELECT DISTINCT f.Found_id, f.Item_name, f.Color, f.Status " +
            "FROM FOUND_ITEM f " +
            "JOIN ITEM_MATCH m ON f.Found_id = m.Found_id " +
            "WHERE m.Match_status IN ('Potential', 'Matched') " +
            "AND f.Status <> 'Closed' " +
            "ORDER BY f.Found_id";

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement availableStatement =
                 connection.prepareStatement(availableQuery);
         ResultSet rs = availableStatement.executeQuery()) {

        boolean foundAny = false;

        while (rs.next()) {
            foundAny = true;

            System.out.println(
                    "Found ID: " + rs.getInt("Found_id") +
                    " | Name: " + rs.getString("Item_name") +
                    " | Color: " + rs.getString("Color") +
                    " | Status: " + rs.getString("Status"));
        }

        if (!foundAny) {
            System.out.println(
                    "No matching found items are available for claiming.");
            return;
        }

        System.out.print("\nEnter Found Item ID from the list: ");

        while (!scanner.hasNextInt()) {
            System.out.println("Invalid input! Enter a number.");
            scanner.next();
        }

        int foundId = scanner.nextInt();
        scanner.nextLine();
        
String activeClaimQuery =
        "SELECT Claim_id, Claim_status " +
        "FROM CLAIM " +
        "WHERE Found_id = ? " +
        "AND Claim_status IN ('Pending', 'Verified')";

try (PreparedStatement activeClaimStatement =
             connection.prepareStatement(activeClaimQuery)) {

    activeClaimStatement.setInt(1, foundId);

    try (ResultSet activeClaimResult =
                 activeClaimStatement.executeQuery()) {

        if (activeClaimResult.next()) {
            System.out.println(
                    "Claim rejected: Found Item ID " + foundId +
                    " already has an active claim (Claim ID: " +
                    activeClaimResult.getInt("Claim_id") +
                    ", Status: " +
                    activeClaimResult.getString("Claim_status") +
                    ").");
            return;
        }
    }
}


        // Validate that the selected found item has an eligible match.
        String validationQuery =
                "SELECT f.Item_name, f.User_id " +
                "FROM FOUND_ITEM f " +
                "WHERE f.Found_id = ? " +
                "AND f.Status <> 'Closed' " +
                "AND EXISTS (" +
                "SELECT 1 FROM ITEM_MATCH m " +
                "WHERE m.Found_id = f.Found_id " +
                "AND m.Match_status IN ('Potential', 'Matched'))";

        String foundItemName;
        int foundItemReporterId;

        try (PreparedStatement validationStatement =
                     connection.prepareStatement(validationQuery)) {

            validationStatement.setInt(1, foundId);

            try (ResultSet validationResult =
                         validationStatement.executeQuery()) {

                if (!validationResult.next()) {
                    System.out.println(
                            "Claim rejected: select a found item with an eligible recorded match.");
                    return;
                }

                foundItemName =
                        validationResult.getString("Item_name");

                foundItemReporterId =
                        validationResult.getInt("User_id");
            }
        }

        // Display registered users.
        System.out.println("\n------ REGISTERED USERS ------");

        String userQuery =
                "SELECT User_id, Name FROM `user` ORDER BY User_id";

        try (PreparedStatement userStatement =
                     connection.prepareStatement(userQuery);
             ResultSet userResult = userStatement.executeQuery()) {

            while (userResult.next()) {
                System.out.println(
                        "User ID: " + userResult.getInt("User_id") +
                        " | Name: " + userResult.getString("Name"));
            }
        }

        System.out.print("\nEnter Claimant User ID from the list: ");

        while (!scanner.hasNextInt()) {
            System.out.println("Invalid input! Enter a number.");
            scanner.next();
        }

        int userId = scanner.nextInt();
        scanner.nextLine();

        // Check that the claimant exists.
        String userValidationQuery =
                "SELECT User_id FROM `user` WHERE User_id = ?";

        try (PreparedStatement userValidationStatement =
                     connection.prepareStatement(userValidationQuery)) {

            userValidationStatement.setInt(1, userId);

            try (ResultSet userValidationResult =
                         userValidationStatement.executeQuery()) {

                if (!userValidationResult.next()) {
                    System.out.println(
                            "Claim rejected: User ID does not exist.");
                    return;
                }
            }
        }

        
String ownershipProof;

while (true) {
    System.out.print("Enter Ownership Proof: ");
    ownershipProof = scanner.nextLine().trim();

    if (!ownershipProof.isEmpty()) {
        break;
    }

    System.out.println(
            "Ownership proof cannot be blank. Please try again."
    );
}


                // Start a transaction for claim insertion and notifications.
        connection.setAutoCommit(false);

        try {
            // Recheck and lock the found item before submitting the claim.
            String finalValidationQuery =
                    "SELECT f.Item_name, f.User_id " +
                    "FROM FOUND_ITEM f " +
                    "WHERE f.Found_id = ? " +
                    "AND f.Status <> 'Closed' " +
                    "AND EXISTS (" +
                    "SELECT 1 FROM ITEM_MATCH m " +
                    "WHERE m.Found_id = f.Found_id " +
                    "AND m.Match_status IN ('Potential', 'Matched')) " +
                    "FOR UPDATE";

            try (PreparedStatement finalValidationStatement =
                         connection.prepareStatement(finalValidationQuery)) {

                finalValidationStatement.setInt(1, foundId);

                try (ResultSet finalResult =
                             finalValidationStatement.executeQuery()) {

                    if (!finalResult.next()) {
                        connection.rollback();

                        System.out.println(
                                "Claim rejected: this found item is no longer eligible for claiming.");

                        return;
                    }

                    foundItemName =
                            finalResult.getString("Item_name");

                    foundItemReporterId =
                            finalResult.getInt("User_id");
                }
            }
            
            // Recheck active claims while holding the found-item lock.
            String transactionClaimQuery =
                    "SELECT Claim_id, Claim_status " +
                    "FROM CLAIM " +
                    "WHERE Found_id = ? " +
                    "AND Claim_status IN ('Pending', 'Verified') " +
                    "FOR UPDATE";

            try (PreparedStatement transactionClaimStatement =
                         connection.prepareStatement(transactionClaimQuery)) {

                transactionClaimStatement.setInt(1, foundId);

                try (ResultSet transactionClaimResult =
                             transactionClaimStatement.executeQuery()) {

                    if (transactionClaimResult.next()) {
                        throw new java.sql.SQLException(
                                "This found item already has an active claim. " +
                                "Claim ID: " +
                                transactionClaimResult.getInt("Claim_id") +
                                ", Status: " +
                                transactionClaimResult.getString("Claim_status"));
                    }
                }
            }


            // Insert claim without manually specifying Claim_id.
            String insertQuery =
                    "INSERT INTO CLAIM " +
                    "(Claim_date, Ownership_proof, Claim_status, User_id, Found_id) " +
                    "VALUES (CURDATE(), ?, 'Pending', ?, ?)";

            int claimId;

            try (PreparedStatement insertStatement =
                         connection.prepareStatement(
                                 insertQuery,
                                 java.sql.Statement.RETURN_GENERATED_KEYS)) {

                insertStatement.setString(1, ownershipProof);
                insertStatement.setInt(2, userId);
                insertStatement.setInt(3, foundId);

                int rowsInserted = insertStatement.executeUpdate();

                if (rowsInserted != 1) {
                    throw new java.sql.SQLException(
                            "Claim could not be inserted.");
                }

                try (ResultSet keys =
                             insertStatement.getGeneratedKeys()) {

                    if (!keys.next()) {
                        throw new java.sql.SQLException(
                                "Claim ID was not generated.");
                    }

                    claimId = keys.getInt(1);
                }
            }

            // Notify the found-item reporter.
            createNotification(
                    connection,
                    "Claim Submitted",
                    "A claim has been submitted for found item: " +
                    foundItemName + ". Claim ID: " + claimId +
                    ". Please arrange claim verification.",
                    foundItemReporterId);

            // Confirm submission to the claimant.
            createNotification(
                    connection,
                    "Claim Confirmation",
                    "Your claim (ID: " + claimId +
                    ") for " + foundItemName +
                    " has been submitted successfully. Status: Pending.",
                    userId);

            // Save the claim and both notifications together.
            connection.commit();

            System.out.println("\nClaim submitted successfully!");
            System.out.println("Generated Claim ID: " + claimId);
            System.out.println("Claim Status: Pending");
            System.out.println(
                    "Notifications saved for the relevant users.");

        } catch (Exception transactionError) {

            // Undo all changes if any operation fails.
            try {
                connection.rollback();
                System.out.println(
                        "Claim submission failed. Database changes rolled back.");
            } catch (Exception rollbackError) {
                System.out.println(
                        "Warning: Rollback failed. Check the database state.");
                rollbackError.printStackTrace();
            }

            throw transactionError;
        }

    } catch (Exception e) {
        System.out.println("Database Operation Failed!");
        e.printStackTrace();
    }
}

public static void verifyClaim(Scanner scanner) {

    System.out.println("\n------ PENDING CLAIMS ------");

    
String pendingQuery =
        "SELECT c.Claim_id, c.Found_id, c.User_id, " +
        "c.Claim_status, f.Item_name " +
        "FROM CLAIM c " +
        "JOIN FOUND_ITEM f ON f.Found_id = c.Found_id " +
        "WHERE c.Claim_status = 'Pending' " +
        "AND f.Status <> 'Closed' " +
        "ORDER BY c.Claim_id";


    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement pendingStatement =
                 connection.prepareStatement(pendingQuery);
         ResultSet rs = pendingStatement.executeQuery()) {

        boolean hasPendingClaims = false;

        while (rs.next()) {
            hasPendingClaims = true;

            System.out.println(
                    "Claim ID: " + rs.getInt("Claim_id") +
                    " | Found ID: " + rs.getInt("Found_id") +
                    " | Item: " + rs.getString("Item_name") +
                    " | Claimant User ID: " + rs.getInt("User_id"));
        }

        if (!hasPendingClaims) {
            System.out.println("No pending claims are available.");
            return;
        }

        // Step 1: Get and validate Claim ID.
        System.out.print("\nEnter Claim ID to verify: ");

        while (!scanner.hasNextInt()) {
            System.out.println("Invalid input! Enter a number.");
            scanner.next();
        }

        int claimId = scanner.nextInt();
        scanner.nextLine();

        String claimQuery =
                "SELECT c.User_id, c.Found_id, f.Item_name, c.Claim_status " +
                "FROM CLAIM c " +
                "JOIN FOUND_ITEM f ON f.Found_id = c.Found_id " +
                "WHERE c.Claim_id = ?";

        int claimantId;
        int foundId;
        String itemName;
        String currentStatus;

        try (PreparedStatement claimStatement =
                     connection.prepareStatement(claimQuery)) {

            claimStatement.setInt(1, claimId);

            try (ResultSet claimResult =
                         claimStatement.executeQuery()) {

                if (!claimResult.next()) {
                    System.out.println("Claim ID not found.");
                    return;
                }

                claimantId = claimResult.getInt("User_id");
                foundId = claimResult.getInt("Found_id");
                itemName = claimResult.getString("Item_name");
                currentStatus = claimResult.getString("Claim_status");
            }
        }

        if (!"Pending".equalsIgnoreCase(currentStatus)) {
            System.out.println(
                    "This claim has already been processed. " +
                    "Only pending claims can be verified.");
            return;
        }

        // Step 2: Display registered staff members only.
        System.out.println("\n------ REGISTERED STAFF USERS ------");

        String staffQuery =
                "SELECT User_id, Name, User_type " +
                "FROM `user` " +
                "WHERE LOWER(TRIM(User_type)) = 'staff' " +
                "ORDER BY User_id";

        boolean hasStaff = false;

        try (PreparedStatement staffStatement =
                     connection.prepareStatement(staffQuery);
             ResultSet staffResult = staffStatement.executeQuery()) {

            while (staffResult.next()) {
                hasStaff = true;

                System.out.println(
                        "User ID: " + staffResult.getInt("User_id") +
                        " | Name: " + staffResult.getString("Name") +
                        " | User Type: " + staffResult.getString("User_type"));
            }
        }

        if (!hasStaff) {
            System.out.println(
                    "No staff users found. Please check the User_type values.");
            return;
        }

        // Step 3: Ask for verifier ID.
        System.out.print("\nEnter Verifier User ID: ");

        while (!scanner.hasNextInt()) {
            System.out.println("Invalid input! Enter a number.");
            scanner.next();
        }

        int verifierId = scanner.nextInt();
        scanner.nextLine();

        // Step 4: Verify that the entered user is actually staff.
        String validateStaffQuery =
                "SELECT User_id FROM `user` " +
                "WHERE User_id = ? " +
                "AND LOWER(TRIM(User_type)) = 'staff'";

        try (PreparedStatement validateStatement =
                     connection.prepareStatement(validateStaffQuery)) {

            validateStatement.setInt(1, verifierId);

            try (ResultSet validateResult =
                         validateStatement.executeQuery()) {

                if (!validateResult.next()) {
                    System.out.println(
                            "Verification rejected! Only registered staff " +
                            "members can verify claims.");
                    return;
                }
            }
        }

        // Step 5: Collect verification details.
        System.out.print("Enter verification remarks: ");
        String remarks = scanner.nextLine();

        System.out.print(
                "Enter verification status (Verified/Rejected): ");
        String status = scanner.nextLine().trim();

        if (!status.equalsIgnoreCase("Verified")
                && !status.equalsIgnoreCase("Rejected")) {
            System.out.println(
                    "Invalid status! Enter Verified or Rejected.");
            return;
        }

        // Normalize the status value.
        status = status.equalsIgnoreCase("Verified")
                ? "Verified" : "Rejected";

        
        // Step 6: Start a transaction.
        connection.setAutoCommit(false);

        try {
            // Recheck and lock the claim to prevent duplicate processing.
            
String lockClaimQuery =
        "SELECT c.Claim_status, f.Status AS Item_status " +
        "FROM CLAIM c " +
        "JOIN FOUND_ITEM f ON f.Found_id = c.Found_id " +
        "WHERE c.Claim_id = ? " +
        "FOR UPDATE";


            try (PreparedStatement lockStatement =
                         connection.prepareStatement(lockClaimQuery)) {

                lockStatement.setInt(1, claimId);

                try (ResultSet lockResult =
                             lockStatement.executeQuery()) {

                    
if (!lockResult.next()
        || !"Pending".equalsIgnoreCase(
                lockResult.getString("Claim_status"))
        || "Closed".equalsIgnoreCase(
                lockResult.getString("Item_status"))) {


                        connection.rollback();

                        System.out.println(
                                "Verification cancelled: this claim is no longer pending.");
                        return;
                    }
                }
            }

            // Insert the verification record.
            String verificationQuery =
                    "INSERT INTO VERIFICATION " +
                    "(Verification_date, Verification_status, Remarks, " +
                    "Claim_id, User_id) " +
                    "VALUES (CURDATE(), ?, ?, ?, ?)";

            try (PreparedStatement verificationStatement =
                         connection.prepareStatement(verificationQuery)) {

                verificationStatement.setString(1, status);
                verificationStatement.setString(2, remarks);
                verificationStatement.setInt(3, claimId);
                verificationStatement.setInt(4, verifierId);

                int rowsInserted =
                        verificationStatement.executeUpdate();

                if (rowsInserted != 1) {
                    throw new java.sql.SQLException(
                            "Verification record could not be inserted.");
                }
            }

            // Update only if the claim is still pending.
            String updateClaimQuery =
                    "UPDATE CLAIM SET Claim_status = ? " +
                    "WHERE Claim_id = ? AND Claim_status = 'Pending'";

            try (PreparedStatement updateStatement =
                         connection.prepareStatement(updateClaimQuery)) {

                updateStatement.setString(1, status);
                updateStatement.setInt(2, claimId);

                int rowsUpdated = updateStatement.executeUpdate();

                if (rowsUpdated != 1) {
                    throw new java.sql.SQLException(
                            "Claim status could not be updated.");
                }
            }

            // Prepare the claimant notification.
            String notificationMessage;

            if (status.equals("Verified")) {
                notificationMessage =
                        "Your claim (ID: " + claimId + ") for " +
                        itemName + " has been verified.";
            } else {
                notificationMessage =
                        "Your claim (ID: " + claimId + ") for " +
                        itemName + " has been rejected. Remarks: " + remarks;
            }

            // Save the notification within the same transaction.
            createNotification(
                    connection,
                    "Claim " + status,
                    notificationMessage,
                    claimantId);

            // Commit all three database changes together.
            connection.commit();

            System.out.println(
                    "\nClaim verification recorded successfully.");
            System.out.println("Claim ID: " + claimId);
            System.out.println("Verification Status: " + status);
            System.out.println(
                    "Verified by Staff User ID: " + verifierId);
            System.out.println(
                    "Notification saved for User ID: " + claimantId);

        } catch (Exception transactionError) {

            try {
                connection.rollback();

                System.out.println(
                        "Verification failed. Database changes rolled back.");

            } catch (Exception rollbackError) {
                System.out.println(
                        "Warning: Rollback failed. Check the database state.");
                rollbackError.printStackTrace();
            }

            throw transactionError;
        }

    } catch (Exception e) {
        System.out.println("Database Operation Failed!");
        e.printStackTrace();
    }
}

public static void recordHandover(Scanner scanner) {

    System.out.println("\n------ VERIFIED CLAIMS ------");

    
String claimsQuery =
        "SELECT c.Claim_id, c.Found_id, c.User_id, f.Item_name " +
        "FROM CLAIM c " +
        "JOIN FOUND_ITEM f ON f.Found_id = c.Found_id " +
        "WHERE c.Claim_status = 'Verified' " +
        "AND f.Status <> 'Closed' " +
        "AND NOT EXISTS (" +
        "    SELECT 1 FROM HANDOVER h " +
        "    WHERE h.Claim_id = c.Claim_id" +
        ") " +
        "ORDER BY c.Claim_id";


    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement claimsStatement =
                 connection.prepareStatement(claimsQuery);
         ResultSet rs = claimsStatement.executeQuery()) {

        boolean hasClaims = false;

        while (rs.next()) {
            hasClaims = true;

            System.out.println(
                    "Claim ID: " + rs.getInt("Claim_id") +
                    " | Found ID: " + rs.getInt("Found_id") +
                    " | Item: " + rs.getString("Item_name") +
                    " | Claimant User ID: " + rs.getInt("User_id"));
        }

        if (!hasClaims) {
            System.out.println(
                    "No verified claims are available for handover.");
            return;
        }

        System.out.print("\nEnter Claim ID for handover: ");

        while (!scanner.hasNextInt()) {
            System.out.println("Invalid input! Enter a number.");
            scanner.next();
        }

        int claimId = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter Handover User ID: ");

        while (!scanner.hasNextInt()) {
            System.out.println("Invalid input! Enter a number.");
            scanner.next();
        }

        int handoverUserId = scanner.nextInt();
        scanner.nextLine();
        // Validate that the handover user is a registered staff member.

String staffValidationQuery =
        "SELECT User_id " +
        "FROM `user` " +
        "WHERE User_id = ? " +
        "AND LOWER(TRIM(User_type)) = 'staff'";


try (PreparedStatement staffStatement =
             connection.prepareStatement(staffValidationQuery)) {

    staffStatement.setInt(1, handoverUserId);

    try (ResultSet staffResult = staffStatement.executeQuery()) {

        if (!staffResult.next()) {
            System.out.println(
                    "Invalid Handover User ID. Only registered staff members can record a handover.");
            return;
        }
    }
}

        System.out.print("Enter Handover Location: ");
        String handoverLocation = scanner.nextLine();

        System.out.print("Enter Handover Remarks: ");
        String remarks = scanner.nextLine();

        // Validate the selected claim again. com
        String validationQuery =
                "SELECT c.User_id, c.Found_id, f.Item_name " +
                "FROM CLAIM c " +
                "JOIN FOUND_ITEM f ON f.Found_id = c.Found_id " +
                "WHERE c.Claim_id = ? " +
                "AND c.Claim_status = 'Verified' " +
                "AND f.Status <> 'Closed'";

        int claimantId;
        int foundId;
        String itemName;

        try (PreparedStatement validationStatement =
                     connection.prepareStatement(validationQuery)) {

            validationStatement.setInt(1, claimId);

            try (ResultSet validationResult =
                         validationStatement.executeQuery()) {

                if (!validationResult.next()) {
                    System.out.println(
                            "Invalid claim. Select an available verified claim.");
                    return;
                }

                claimantId = validationResult.getInt("User_id");
                foundId = validationResult.getInt("Found_id");
                itemName = validationResult.getString("Item_name");
            }
        }

       
        // Start a transaction for the handover operation.
        connection.setAutoCommit(false);

        try {
            // Lock the claim and found item, then revalidate their status.
            
String lockQuery =
        "SELECT c.User_id, c.Found_id, f.Item_name, " +
        "c.Claim_status, f.Status AS Item_status, " +
        "EXISTS (" +
        "    SELECT 1 FROM HANDOVER h " +
        "    WHERE h.Claim_id = c.Claim_id" +
        ") AS Has_Handover " +
        "FROM CLAIM c " +
        "JOIN FOUND_ITEM f ON f.Found_id = c.Found_id " +
        "WHERE c.Claim_id = ? " +
        "FOR UPDATE";


            try (PreparedStatement lockStatement =
                         connection.prepareStatement(lockQuery)) {

                lockStatement.setInt(1, claimId);

                try (ResultSet lockResult =
                             lockStatement.executeQuery()) {

                    
if (!lockResult.next()
        || !"Verified".equalsIgnoreCase(
                lockResult.getString("Claim_status"))
        || "Closed".equalsIgnoreCase(
                lockResult.getString("Item_status"))
        || lockResult.getBoolean("Has_Handover")) {


                        connection.rollback();

                        System.out.println(
                                "Handover cancelled: the claim is no longer verified or the item is already closed.");
                        return;
                    }

                    claimantId = lockResult.getInt("User_id");
                    foundId = lockResult.getInt("Found_id");
                    itemName = lockResult.getString("Item_name");
                }
            }

            // Record the handover.
            String insertQuery =
                    "INSERT INTO HANDOVER " +
                    "(Handover_date, Handover_location, Remarks, Claim_id, User_id) " +
                    "VALUES (CURDATE(), ?, ?, ?, ?)";

            try (PreparedStatement insertStatement =
                         connection.prepareStatement(insertQuery)) {

                insertStatement.setString(1, handoverLocation);
                insertStatement.setString(2, remarks);
                insertStatement.setInt(3, claimId);
                insertStatement.setInt(4, handoverUserId);

                int rowsInserted = insertStatement.executeUpdate();

                if (rowsInserted != 1) {
                    throw new java.sql.SQLException(
                            "Handover record could not be inserted.");
                }
            }

            // Close the found item only if it is not already closed.
            String updateItemQuery =
                    "UPDATE FOUND_ITEM " +
                    "SET Status = 'Closed' " +
                    "WHERE Found_id = ? AND Status <> 'Closed'";

            try (PreparedStatement updateStatement =
                         connection.prepareStatement(updateItemQuery)) {

                updateStatement.setInt(1, foundId);

                int rowsUpdated = updateStatement.executeUpdate();

                if (rowsUpdated != 1) {
                    throw new java.sql.SQLException(
                            "Found item could not be closed.");
                }
            }

            // Notify the claimant within the same transaction.
            createNotification(
                    connection,
                    "Handover Successful",
                    "Successful handover completed for " + itemName +
                    " (Claim ID: " + claimId + "). Location: " +
                    handoverLocation + ".",
                    claimantId);

            // Commit the handover, item status, and notification together.
            connection.commit();

            System.out.println("\nHandover recorded successfully!");
            System.out.println("Item Status: Closed");
            System.out.println(
                    "Notification saved for claimant User ID: " + claimantId);

        } catch (Exception transactionError) {

            try {
                connection.rollback();

                System.out.println(
                        "Handover failed. Database changes rolled back.");

            } catch (Exception rollbackError) {
                System.out.println(
                        "Warning: Rollback failed. Check the database state.");
                rollbackError.printStackTrace();
            }

            throw transactionError;
        }

    } catch (Exception e) {
        System.out.println("Database Operation Failed!");
        e.printStackTrace();
    }
}


public static void findMatchingItems(Scanner scanner) {

    scanner.nextLine();

    System.out.print("Enter Lost Item ID: ");

    while (!scanner.hasNextInt()) {
        System.out.println("Invalid input! Please enter a number.");
        scanner.next();
    }

    int lostId = scanner.nextInt();
    scanner.nextLine();

    try (Connection connection = DatabaseConnection.getConnection()) {

        String checkQuery =
                "SELECT COUNT(*) FROM LOST_ITEM WHERE Lost_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(checkQuery)) {

            statement.setInt(1, lostId);

            try (ResultSet rs = statement.executeQuery()) {

                rs.next();

                if (rs.getInt(1) == 0) {
                    System.out.println("Lost item ID not found.");
                    return;
                }
            }
        }

        System.out.println("\n----------- MATCHING ITEMS -----------");

        checkPotentialMatches(connection, "LOST", lostId);

        // Display all recorded matches for this lost item.
        String query =
                "SELECT m.Match_id, m.Match_date, m.Match_score, " +
                "m.Match_status, f.Found_id, f.Item_name, f.Color " +
                "FROM ITEM_MATCH m " +
                "JOIN FOUND_ITEM f ON f.Found_id = m.Found_id " +
                "WHERE m.Lost_id = ? " +
                "ORDER BY m.Match_id";

        try (PreparedStatement statement =
                     connection.prepareStatement(query)) {

            statement.setInt(1, lostId);

            try (ResultSet rs = statement.executeQuery()) {

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println(
                            "Match ID: " + rs.getInt("Match_id") +
                            " | Found ID: " + rs.getInt("Found_id") +
                            " | Item: " + rs.getString("Item_name") +
                            " | Color: " + rs.getString("Color") +
                            " | Score: " + rs.getBigDecimal("Match_score") +
                            " | Status: " + rs.getString("Match_status") +
                            " | Date: " + rs.getDate("Match_date"));
                }

                if (!found) {
                    System.out.println("No matches found.");
                }
            }
        }

    } catch (Exception e) {
        System.out.println("Database Operation Failed!");
        e.printStackTrace();
    }
}


public static void createNotification(
        Connection connection,
        String notificationType,
        String message,
        int userId) throws java.sql.SQLException {

    String query =
            "INSERT INTO NOTIFICATION " +
            "(Notification_type, Message, Notification_date, Is_read, User_id) " +
            "VALUES (?, ?, CURDATE(), 'No', ?)";

    try (PreparedStatement statement =
                 connection.prepareStatement(query)) {

        statement.setString(1, notificationType);
        statement.setString(2, message);
        statement.setInt(3, userId);

        statement.executeUpdate();
    }
}

public static void checkPotentialMatches(
        Connection connection,
        String itemType,
        int itemId) throws java.sql.SQLException {

    String query =
            "SELECT l.Lost_id, l.Item_name, l.Color, " +
            "l.User_id AS Lost_User_id, f.Found_id " +
            "FROM LOST_ITEM l " +
            "JOIN FOUND_ITEM f " +
            "ON LOWER(TRIM(l.Item_name)) = LOWER(TRIM(f.Item_name)) " +
            "AND LOWER(TRIM(l.Color)) = LOWER(TRIM(f.Color)) " +
            "AND l.Category_id = f.Category_id " +
            "WHERE " +
            ("LOST".equalsIgnoreCase(itemType)
                    ? "l.Lost_id = ?"
                    : "f.Found_id = ?");

    boolean matchFound = false;

    try (PreparedStatement statement =
                 connection.prepareStatement(query)) {

        statement.setInt(1, itemId);

        try (ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {

                matchFound = true;

                int lostId = rs.getInt("Lost_id");
                int foundId = rs.getInt("Found_id");
                int lostUserId = rs.getInt("Lost_User_id");

                // Check whether this pair has already been recorded.
                String duplicateQuery =
                        "SELECT COUNT(*) FROM ITEM_MATCH " +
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
            "INSERT INTO ITEM_MATCH " +
            "(Match_date, Match_score, Match_status, " +
            "Lost_id, Found_id) " +
            "VALUES (CURDATE(), 100.00, 'Potential', ?, ?)";

    boolean inserted = false;

    try (PreparedStatement matchStatement =
                 connection.prepareStatement(insertMatch)) {

        matchStatement.setInt(1, lostId);
        matchStatement.setInt(2, foundId);

        inserted = matchStatement.executeUpdate() > 0;

    } catch (java.sql.SQLIntegrityConstraintViolationException e) {

        // Another operation may have inserted this pair first.
        System.out.println(
                "This item pair is already recorded. " +
                "No duplicate match was created.");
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

        System.out.println(
                "\nPotential match found for Lost Item ID: " +
                lostId + " and Found Item ID: " + foundId);

        System.out.println(
                "Notification saved for User ID: " + lostUserId);
    }
                } else {

                    System.out.println(
                            "\nThis item pair is already recorded as a match. " +
                            "No duplicate match or notification was created.");
                }
            }
        }
    }

    if (!matchFound) {
        System.out.println("No matches found.");
    }
}

}

