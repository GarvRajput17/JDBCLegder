import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.sql.*;


public class order {
    private Connection connection;
    private Scanner scanner;

    public order(Connection connection) {
        this.connection = connection;
        this.scanner = new Scanner(System.in);

    }

    public void placeOrder() {
        try {
            // Set autocommit to false and configure isolation for the whole flow
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);

            // Create new order (no commit inside helper)
            int orderId = createNewOrder();
    
            // Store order items in a list of order items
            List<orderItem> orderItems = collectorderItems();
            if (orderItems.isEmpty()) {
                String sqlQuery = "DELETE FROM orders WHERE order_id = " + orderId;
                Statement statement = connection.createStatement();
                statement.executeUpdate(sqlQuery);
                init.print("Order cancelled due to invalid product ID");
                connection.rollback();
                return;
            }

            // Validate quantities before inserting anything
            for (orderItem item : orderItems) {
                if (item.quantity <= 0) {
                    connection.rollback();
                    throw new SQLException("Quantity must be greater than 0. Transaction rolled back.");
                }
            }

            // Insert order items into the database within the same transaction
            insertOrderItems(orderId, orderItems);

            // Commit the entire transaction once
            connection.commit();

            System.out.println("Order placed successfully with order ID: " + orderId);
        } 
        catch (SQLException e) {
            System.err.println("Error while placing order: " + e.getMessage());
            try {
                connection.rollback();
            } 
            catch (SQLException rollbackEx) {
                System.err.println("Error while rolling back transaction: " + rollbackEx.getMessage());
            }
        }
    }
    
    public int createNewOrder() throws SQLException {
        Statement statement = connection.createStatement();
        ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM orders");
        rs.next();
        int newOrderId = rs.getInt(1) + 1;
    
        String dateStr = getCurrentDate.getDate();
        String insertOrder = "INSERT INTO orders (order_id, order_date, order_status) VALUES (" 
                            + newOrderId + ", STR_TO_DATE('" 
                            + dateStr + "', '%Y-%m-%d'), false)";
    
        statement.executeUpdate(insertOrder);
        statement.close();
        //rs.close();
        return newOrderId;
    }

    public List<orderItem> collectorderItems() throws SQLException {
        List<orderItem> ordersList = new ArrayList<>();
        boolean continueOrdering = true;
    
        while (continueOrdering) {
            System.out.print("Enter product ID: ");
            int productId = scanner.nextInt();
    
            System.out.print("Enter Quantity: ");
            int quantity = scanner.nextInt();
    
            // Check if the product exists in the menu
            String checkMenuItem = "SELECT product_name, price FROM menu WHERE product_id = " + productId;
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery(checkMenuItem);
    
            if (rs.next()) {
                // Add the item to the list
                ordersList.add(new orderItem(productId, rs.getString("product_name"), quantity, rs.getDouble("price")));
            } else {
                throw new SQLException("Product ID " + productId + " not found in the menu.");
            }
    
            System.out.print("Do you want to add more items? (yes/no): ");
            String response = scanner.next().toLowerCase();
            if (response.equals("no")) {
                continueOrdering = false;
            }
        }
    
        return ordersList;
    }

    public void insertOrderItems(int orderId, List<orderItem> items) throws SQLException {
        Statement statement = null;
        try {
            statement = connection.createStatement();
    
            for (orderItem item : items) {
                String insertItem = "INSERT INTO order_items (product_id, order_id, product_name, quantity, price_per_item) "
                        + "VALUES (" + item.productId + ", " + orderId + ", '" 
                        + item.productName + "', " + item.quantity + ", " + item.price + ")";
                statement.executeUpdate(insertItem);
            }
        } catch (SQLException e) {
            if (connection != null) {
                connection.rollback(); // Rollback the transaction on error
            }
            throw new SQLException("Error while inserting order items: " + e.getMessage());
        } 
        finally {
            if (statement != null) {
                statement.close();
            }
        }
    }
    
    public void viewCustomerOrder(int orderId) throws SQLException {
        Statement statement = connection.createStatement();
        String viewQuery = "SELECT product_name, quantity FROM order_items WHERE order_id = " + orderId;
        ResultSet rs = statement.executeQuery(viewQuery);
        
        System.out.println("\nOrder ID: " + orderId);
        System.out.println("Item\t\tQuantity");
        System.out.println("-------------------");
        while(rs.next()) {
            System.out.printf("%-15s %d%n", 
                rs.getString("product_name"), 
                rs.getInt("quantity"));
        }
        statement.close();
    }
    
    public double calculateTotalBillAmount(int orderId) throws SQLException {
        Statement statement = connection.createStatement();
        String totalQuery = "SELECT SUM(quantity * price_per_item) as total FROM order_items WHERE order_id = " + orderId;
        ResultSet rs = statement.executeQuery(totalQuery);
        rs.next();
        double total = rs.getDouble("total");
       statement.close();
        return total;
    }

    private static class orderItem {
        int productId;
        String productName;
        int quantity;
        double price;

        orderItem(int productId, String productName, int quantity, double price) {
            this.productId = productId;
            this.productName = productName;
            this.quantity = quantity;
            this.price = price;
        }
    }

}

