import java.sql.*;
import java.util.Scanner;

public class EVPartsStore {
    private static final String DB_URL = "jdbc:sqlite:Checkpoint2-dbase.sqlite";

    public static void main(String[] args) {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            if (conn != null) {
                conn.createStatement().execute("PRAGMA foreign_keys = ON;");
                runMenu(conn);
            }
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }

    private static void runMenu(Connection conn) {
        Scanner scanner = new Scanner(System.in);
        int choice = -1;
        while (choice != 0) {
            System.out.println("\n=== EV Parts Store Menu ===");
            System.out.println("1. Browse Parts by Category");
            System.out.println("2. View Low Stock Alerts");
            System.out.println("3. Update Part Price");
            System.out.println("4. Add New Supplier");
            System.out.println("5. Restock Low Inventory");
            System.out.println("6. Check High-Value Categories");
            System.out.println("7. Remove Vehicle Model");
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
                        updatePartPrice(conn, scanner);
                        break;
                    case 4:
                        addSupplier(conn, scanner);
                        break;
                    case 5:
                        restockLowInventory(conn);
                        break;
                    case 6:
                        checkHighValueCategories(conn);
                        break;
                    case 7:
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
        System.out.print("Enter category (e.g., Electrical, Cooling System): ");
        String cat = scanner.nextLine();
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
        System.out.print("Enter new unit price: ");
        double newPrice = scanner.nextDouble();
        scanner.nextLine();

        String sql = "UPDATE Part SET unit_price = ? WHERE part_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, newPrice);
            pstmt.setInt(2, partId);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("Part price updated successfully.");
            } else {
                System.out.println("Part ID not found.");
            }
        } catch (SQLException e) {
            System.err.println("Update failed: " + e.getMessage());
        }
    }

    private static void addSupplier(Connection conn, Scanner scanner) {
        System.out.print("Enter Supplier ID: ");
        int id = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Enter Supplier Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Contact Info: ");
        String contact = scanner.nextLine();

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
}