import java.sql.*;
import java.util.Scanner;

public class EVPartsStore {
    private static final String DB_URL = "jdbc:sqlite:Checkpoint2-dbase.sqlite";

    public static void main(String[] args) {
    try {
        Class.forName("org.sqlite.JDBC");

        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                conn.createStatement().execute(
                    "PRAGMA foreign_keys = ON;"
                );
                runMenu(conn);
            }
        }

    } catch (Exception e) {
        System.err.println("Database error: " + e.getMessage());
        e.printStackTrace();
    }
}

    private static void runMenu(Connection conn) {
        Scanner scanner = new Scanner(System.in);
        int choice = -1;
        while (choice != 0) {
            System.out.println("\n=== EV Parts Store Menu ===");
            System.out.println("1. Browse Parts by Category");
            System.out.println("2. View Low Stock Alerts");
            System.out.println("3. Add New Part");
            System.out.println("4. Update Part Price");
            System.out.println("5. Remove Part");
            System.out.println("6. Add New Supplier");
            System.out.println("7. Update Supplier Contact");
            System.out.println("8. Remove Supplier");
            System.out.println("9. Restock Low Inventory");
            System.out.println("10. Check High-Value Categories");
            System.out.println("11. Remove Vehicle Model");
            System.out.println("0. Exit");
            System.out.print("Select an option: ");
            
            if (scanner.hasNextInt()) {
                choice = scanner.nextInt();
                scanner.nextLine(); 
                switch (choice) {
                    case 1:
                        browsePartsByCategory(conn, scanner);
                        break;
                    case 2:
                        viewLowStockAlerts(conn);
                        break;
                    case 3:
                        addPart(conn, scanner);
                        break;
                    case 4:
                        updatePartPrice(conn, scanner);
                        break;
                    case 5:
                        removePart(conn, scanner);
                        break;
                    case 6:
                        addSupplier(conn, scanner);
                        break;
                    case 7:
                        updateSupplier(conn, scanner);
                        break;
                    case 8:
                        removeSupplier(conn, scanner);
                        break;
                    case 9:
                        restockLowInventory(conn);
                        break;
                    case 10:
                        checkHighValueCategories(conn);
                        break;
                    case 11:
                        removeVehicleModel(conn, scanner);
                        break;
                    case 0:
                        System.out.println("Exiting application.");
                        break;
                    default:
                        System.out.println("Invalid selection. Try again.");
                        break;
                }
            } else {
                scanner.next();
                System.out.println("Please enter a valid number.");
            }
        }
        scanner.close();
    }

    private static void browsePartsByCategory(Connection conn, Scanner scanner) {
        String catSql = "SELECT DISTINCT category FROM Part ORDER BY category";
        String[] categories;
        int count = 0;

        try (PreparedStatement pstmt = conn.prepareStatement(catSql);
            ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    count++;
                }
                categories = new String[count];

                try (ResultSet rs2 = pstmt.executeQuery()) {
                    int index = 0;

                    System.out.println("\n=== Browse Parts By Category ===");
                    
                    while (rs2.next()) {
                        categories[index] = rs2.getString("category");
                        System.out.println((index + 1) + ". " + categories[index]);
                            index++;
                    }
                }
            } catch (SQLException e) {
                System.err.println("Failed to retrieve categories: " + e.getMessage());
                return;
            }
        System.out.print("\nSelect an option: ");
        int choice; 
        try {
            choice = Integer.parseInt(scanner.nextLine());
            if (choice < 1 || choice > count) {
                System.out.println("Invalid Selection.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Enter valid selection.");
            return;
        }

        String cat = categories[choice - 1];
            String sql = "SELECT part_id, part_name, unit_price, stock_qty FROM Part WHERE category = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cat);
            try (ResultSet rs = pstmt.executeQuery()) {
                System.out.printf("%-5s | %-30s | %-10s | %-5s\n", "ID", "Part Name", "Price", "Stock");
                System.out.println("-".repeat(60));
                while (rs.next()) {
                    System.out.printf("%-5d | %-30s | $%-9.2f | %-5d\n",
                            rs.getInt("part_id"),
                            rs.getString("part_name"),
                            rs.getDouble("unit_price"),
                            rs.getInt("stock_qty"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Query failed: " + e.getMessage());
        }
    }

    private static void viewLowStockAlerts(Connection conn) {
        String sql = "SELECT part_id, part_name, stock_qty, reorder_threshold FROM LowStockAlerts";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-5s | %-30s | %-8s | %-9s\n", "ID", "Part Name", "Stock", "Threshold");
            System.out.println("-".repeat(60));
            boolean found = false;
            while (rs.next()) {
                found = true;
                System.out.printf("%-5d | %-30s | %-8d | %-9d\n",
                        rs.getInt("part_id"),
                        rs.getString("part_name"),
                        rs.getInt("stock_qty"),
                        rs.getInt("reorder_threshold"));
            }
            if (!found) System.out.println("No low stock alerts currently.");
        } catch (SQLException e) {
            System.err.println("Failed to fetch alerts: " + e.getMessage());
        }
    }

    private static void updatePartPrice(Connection conn, Scanner scanner) {
        System.out.print("Enter Part ID to update: ");
        int partId = scanner.nextInt();
        scanner.nextLine();
        // After asking for part id, show the part's current name and price.
        String selectSql = "SELECT part_name, unit_price FROM Part WHERE part_id = ?";
        
        try (PreparedStatement pstmt = conn.prepareStatement(selectSql)) {
            pstmt.setInt(1, partId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String partName = rs.getString("part_name");
                    double currentPrice = rs.getDouble("unit_price");
                    System.out.printf("%-5s | %-30s | %-10s\n", "ID", "Part Name", "Current Price");
                    System.out.println("-".repeat(55));
                    System.out.printf("%-5d | %-30s | $%-9.2f\n", partId, partName, currentPrice);

                    System.out.print("Enter new unit price: ");
                    double newPrice = scanner.nextDouble();
                    scanner.nextLine();

                    String sql = "UPDATE Part SET unit_price = ? WHERE part_id = ?";
                    try (PreparedStatement upstmt = conn.prepareStatement(sql)) {
                        upstmt.setDouble(1, newPrice);
                        upstmt.setInt(2, partId);
                        int rows = upstmt.executeUpdate();
                        if (rows > 0) {
                            System.out.println("Part price updated successfully.");
                        } else {
                            System.out.println("Failed to update.");
                        }
                    }
                    } else {
                        System.out.println("Part ID not found.");
                }
            }
        }  catch (SQLException e) {
                        System.err.println("Update failed: " + e.getMessage());
        }
        
    }

    private static void addSupplier(Connection conn, Scanner scanner) {
        // Ask for user to input new supplier ID, name, and contact info (email)
        System.out.print("Enter Supplier ID: ");
        int id = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Enter Supplier Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Contact Info: ");
        String contact = scanner.nextLine();
        // Inserts the inputted data using PreparedStatement to protect from SQL injections.
        String sql = "INSERT INTO Supplier (supplier_id, supplier_name, contact_info) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.setString(2, name);
            pstmt.setString(3, contact);
            pstmt.executeUpdate();
            System.out.println("New supplier added successfully.");
        } catch (SQLException e) {
            System.err.println("Insert failed: " + e.getMessage());
        }
    }

    private static void updateSupplier(Connection conn, Scanner scanner) {
        // Asks for user input of Supplier ID
        System.out.print("Enter Supplier ID: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        String selectSql = "SELECT supplier_name, contact_info FROM Supplier WHERE supplier_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(selectSql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String supplierName = rs.getString("supplier_name");
                    String currentContact = rs.getString("contact_info");

                    System.out.println("\n=== Supplier Information ===");
                    System.out.printf("%-5s | %-30s | %-25s\n",  "ID", "Supplier Name", "Contact Info");
                    System.out.println("-".repeat(70));
                    System.out.printf("%-5d | %-30s | %-25s\n", id, supplierName, currentContact);
                    //Asks for user input on new contact information
                    System.out.print("\nEnter new contact information: ");
                    String newContact = scanner.nextLine();
                    String updateSql = "UPDATE Supplier SET contact_info = ? WHERE supplier_id = ?";

                    try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                        updateStmt.setString(1, newContact);
                        updateStmt.setInt(2, id);
                        int rows = updateStmt.executeUpdate();
                        if (rows > 0) {
                        System.out.println("\nSupplier contact updated successfully!");
                        } else {
                        System.out.println("Failed to update supplier contact.");
                        }
                    }
                } else {
                    System.out.println("Supplier ID not found.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Update failed: " + e.getMessage());
        }
    }

    private static void removeSupplier(Connection conn, Scanner scanner) {
        // User inputs supplier id to be deleted
        System.out.print("Enter Supplier ID to remove: ");
        int id = scanner.nextInt();
        scanner.nextLine();
        // SQL deletes the supplier with the id that was inputted.
        String sql = "DELETE FROM Supplier WHERE supplier_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Supplier removed successfully.");
            } else {
                System.out.println("Supplier ID not found.");
            }
        } catch (SQLException e) {
            System.err.println("Delete failed: " + e.getMessage());
        }
    }

    private static void restockLowInventory(Connection conn) {
        String sql = "UPDATE Part SET stock_qty = stock_qty + 20 WHERE stock_qty <= reorder_threshold";
        try (Statement stmt = conn.createStatement()) {
            int rows = stmt.executeUpdate(sql);
            System.out.println("Restocked " + rows + " low-inventory parts (added 20 units each and logged triggers).");
        } catch (SQLException e) {
            System.err.println("Restock failed: " + e.getMessage());
        }
    }

    private static void checkHighValueCategories(Connection conn) {
        String sql = "SELECT category, AVG(unit_price) AS average_price, COUNT(part_id) AS total_parts FROM Part GROUP BY category HAVING AVG(unit_price) > 500";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-20s | %-15s | %-10s\n", "Category", "Avg Price", "Total Parts");
            System.out.println("-".repeat(50));
            while (rs.next()) {
                System.out.printf("%-20s | $%-14.2f | %-10d\n",
                        rs.getString("category"),
                        rs.getDouble("average_price"),
                        rs.getInt("total_parts"));
            }
        } catch (SQLException e) {
            System.err.println("Query failed: " + e.getMessage());
        }
    }

    private static void removeVehicleModel(Connection conn, Scanner scanner) {
        System.out.print("Enter Vehicle Model ID to remove: ");
        int modelId = scanner.nextInt();
        scanner.nextLine();

        String sql = "DELETE FROM Vehicle_Model WHERE model_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, modelId);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Vehicle model removed successfully.");
            } else {
                System.out.println("Vehicle model ID not found.");
            }
        } catch (SQLException e) {
            System.err.println("Delete failed: " + e.getMessage());
        }
    }


    private static void addPart(Connection conn, Scanner scanner) {
        //User inputs the ID, name, category, unit price, stock quantity, and reorder threshold of new part
        System.out.print("Enter Part ID: ");
        int id = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter Part Name: ");
        String partName = scanner.nextLine();

        System.out.print("Enter Category: ");
        String category = scanner.nextLine();

        System.out.print("Enter Unit Price: ");
        double unitPrice = scanner.nextDouble();

        System.out.print("Enter Stock Quantity: ");
        int stock = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter Reorder Threshold: ");
        int reorder = scanner.nextInt();
        scanner.nextLine();

        // Insert the new part with sql and using prepared statement to protect from sql injection.
        String sql = "INSERT INTO Part (part_id, part_name, category, unit_price, stock_qty, reorder_threshold) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                pstmt.setString(2, partName);
                pstmt.setString(3, category);
                pstmt.setDouble(4, unitPrice);
                pstmt.setInt(5, stock);
                pstmt.setInt(6, reorder);
                pstmt.executeUpdate();
                System.out.println("New part added successfully.");
            } catch (SQLException e) {
                System.err.println("Insert failed: " + e.getMessage());
            }
    }

    private static void removePart(Connection conn, Scanner scanner) {
        // Ask user to input part ID
        System.out.print("Enter Part ID to remove: ");
        int id = scanner.nextInt();
        scanner.nextLine();
        // Delete the part with the part id the user inputted.
        String sql = "DELETE FROM Part WHERE part_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Part removed successfully.");
            } else {
                System.out.println("Part ID not found.");
            }
        } catch (SQLException e) {
            System.err.println("Delete failed: " + e.getMessage());
        }
    }
}


