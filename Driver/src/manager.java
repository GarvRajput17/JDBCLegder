import java.util.Scanner;
import java.sql.*;

public class manager {
    private Connection connection;
    private Scanner scanner;

    public manager(Connection connection) {
        this.connection = connection;
        this.scanner = new Scanner(System.in);

    }

    public void addMenuItem() throws SQLException {
        try {
            // set autocommit to false
            connection.setAutoCommit(false);
            // create new menu item
            Statement statement = connection.createStatement();
            ResultSet rs = statement.executeQuery("SELECT COUNT(*) FROM menu");
            rs.next();
            int newProductId = rs.getInt(1) + 1;
            // collect menu item details
            init.print("Enter menu item name: ");
            String productName = scanner.nextLine();
            init.print("Enter menu item price: ");
            double productPrice = scanner.nextDouble();
            Statement statement1 = connection.createStatement();
            // sql query to insert menu item
            String sqlMenuInsert = "INSERT INTO menu (product_id, product_name, price) VALUES (" 
                                + newProductId + ", '" 
                                + productName + "', " 
                                + productPrice + ")";
            if (productPrice <= 0) {
                init.print("Invalid price. Please enter a positive value.");
                // flaw found, rollback the transaction
                connection.rollback();
                return;
            }

            statement1.executeUpdate(sqlMenuInsert);
            connection.commit();
            // successfully added menu item
            init.print("Menu item added successfully with product ID: " + newProductId);
        } catch (SQLException e) {
            init.print("Error while adding menu item: " + e.getMessage());
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                init.print("Error while rolling back transaction: " + rollbackEx.getMessage());
            }
        }
        
    }

    public void GenerateBill() throws SQLException {
        try {
            connection.setAutoCommit(false);
    
            init.print("Enter order ID to generate bill: ");
            int orderId = scanner.nextInt();
    
            Statement statement = connection.createStatement();
            ResultSet orderCheck = statement.executeQuery(
                "SELECT order_status FROM orders WHERE order_id = " + orderId
            );
    
            // Check if the order exists and store the order status
            boolean orderStatus = false;
            if (orderCheck.next()) {
                orderStatus = orderCheck.getBoolean("order_status");
            } else {
                throw new SQLException("Order ID " + orderId + " not found");
            }
            orderCheck.close();
    
            // Get bill count for new bill ID
            ResultSet billCount = statement.executeQuery("SELECT COUNT(*) FROM billing");
            billCount.next();
            int newBillId = billCount.getInt(1) + 1;
            billCount.close(); // Close the ResultSet after use
    
            // Calculate total using helper function from order.java
            order Order = new order(connection);
            double totalAmount = Order.calculateTotalBillAmount(orderId);
    
            init.print("Enter payment method (Cash/Card/UPI): ");
            String paymentMethod = scanner.next();
    
            // Insert bill regardless of order status
            String insertBill = "INSERT INTO billing (bill_id, order_id, total_amount, billing_info, is_processed) "
                    + "VALUES (" + newBillId + ", " + orderId + ", "
                    + totalAmount + ", '" + paymentMethod + "', false)";
    
            statement.executeUpdate(insertBill);
    
            // Display bill details using helper function from order.java
            
    
            // Check order status after insertion and rollback if false
            if (!orderStatus) { // Use the stored value instead of accessing ResultSet
                connection.rollback();
                init.print("Bill generation rolled back: Order not completed");
                return;
            }

            init.print("\n**** BILL GENERATED ****");
            init.print("Bill ID: " + newBillId);
            init.print("Order ID: " + orderId);
            Order.viewCustomerOrder(orderId);
            init.print("Total Amount: $" + totalAmount);
            init.print("Payment Method: " + paymentMethod);
            init.print("\n");
    
            connection.commit();
    
        } catch (SQLException e) {
            connection.rollback(); // Rollback in case of any exception
            throw new SQLException("Bill generation failed: " + e.getMessage());
        }
    }
    public void payBill() throws SQLException {
        try {
            connection.setAutoCommit(false);
            
            init.print("Enter bill ID to process payment: ");
            int billId = scanner.nextInt();
            
            Statement statement = connection.createStatement();
                      
            // Check if bill exists and not already processed
            ResultSet billCheck = statement.executeQuery(
                "SELECT bill_id, is_processed from billing where bill_id = " + billId
            );
            
            if (!billCheck.next()) {
                throw new SQLException("Bill ID " + billId + " not found");
            }
            
            if (billCheck.getBoolean("is_processed") == true) {
                throw new SQLException("Bill is already paid");
            }
            // Update bill status to processed
            String updateBill = "UPDATE billing SET is_processed = true WHERE bill_id = " + billId;
            statement.executeUpdate(updateBill);
            
            init.print("Payment processed successfully for Bill ID: " + billId);
            
            connection.commit();
            statement.close();
            
        } catch (SQLException e) {
            connection.rollback();
            throw new SQLException("Payment processing failed: " + e.getMessage());
        }
    }
    public void changeOrderStatus() throws SQLException {
        try {
            connection.setAutoCommit(false);
            init.print("Enter order ID to change status: ");
            int orderId = scanner.nextInt();     
            //boolean newStatus = scanner.nextBoolean();
            Statement statement = connection.createStatement();
            String updateOrderStatus = "UPDATE orders SET order_status = " + true + " WHERE order_id = " + orderId;
            statement.executeUpdate(updateOrderStatus);
            connection.commit();
            init.print("Order status changed successfully for Order ID: " + orderId);
        }
        catch (SQLException e) {
            connection.rollback();
            throw new SQLException("Error while changing order status: " + e.getMessage());
        }
    }

    public void viewTotalBills() throws SQLException {
        try {
            connection.setAutoCommit(false);
            Statement statement = connection.createStatement();
    
            // SQL query to get total bills of the day
            String getTotalBills = 
                "SELECT o.order_id, SUM(b.total_amount) AS total_bills " +
                "FROM bills b " +
                "INNER JOIN orders o ON b.order_id = o.order_id " +
                "WHERE DATE(o.order_date) = CURDATE() " +
                "GROUP BY o.order_id";
    
            ResultSet rs = statement.executeQuery(getTotalBills);
    
            if (rs.next()) {
                double totalBills = rs.getDouble("total_bills");
                init.print("Total bills of the day: $" + totalBills);
            } else {
                init.print("No processed bills found for today.");
            }
    
            connection.commit();
        } 
        catch (SQLException e) {
            throw new SQLException("Error while viewing total bills: " + e.getMessage());
        }
    }
    
    
}
    