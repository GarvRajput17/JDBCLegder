import java.sql.*;
import java.util.Scanner;

public class init {
    // initialising the jdbc sql server
    static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";
    static final String DB_URL = "jdbc:mysql://localhost:3306/restaurant_billing";

    // Database credentials
    static final String USER = "root";
    static final String PASS = "Grezgarv#7";

    static void print(String str) { 
        System.out.println(str);
    }

    public static void main(String args[]) {
        Scanner sc = new Scanner(System.in);
        Connection connection = null;
        Statement statement = null;
        try {
            Class.forName(JDBC_DRIVER);
            print("Connecting to database...");
        
            connection = DriverManager.getConnection(DB_URL, USER, PASS);
            if (connection != null) {
                print("Successfully connected to the database!");
            } else {
                System.err.println("Failed to connect to the database");
            }
            connection.setAutoCommit(false);
            statement = connection.createStatement();

            while(true) {
                print("\nWelcome to the Restaurant Billing System!");
                print("Please select your role:");
                print("1. Customer");
                print("2. Manager");
                print("3. Exit");
                int choice = sc.nextInt();

                if (choice == 1) {
                    while(true) {
                        print("\nWelcome Customer!");
                        print("Please select your choice:");
                        print("1. View Menu");
                        print("2. Place Order");
                        print("3. View Order");
                        print("4. Back to Main Menu");
                        int customerChoice = sc.nextInt();

                        if (customerChoice == 1) {
                            String get_menu = "SELECT * FROM menu";
                            ResultSet menuResultSet = statement.executeQuery(get_menu);
                            print("\n*** MENU ***");
                            while (menuResultSet.next()) {
                                print("Item ID: " + menuResultSet.getInt("product_id"));
                                print("Item Name: " + menuResultSet.getString("product_name"));
                                print("Item Price: $" + menuResultSet.getDouble("price"));
                                print("------------");
                            }
                            menuResultSet.close();
                        }
                        else if (customerChoice == 2) {
                            order orderManager = new order(connection);
                            orderManager.placeOrder();
                        }
                        else if (customerChoice == 3) {
                            print("Enter Order ID: ");
                            int orderId = sc.nextInt();
                            order orderManager = new order(connection);
                            orderManager.viewCustomerOrder(orderId);
                        }
                        else if (customerChoice == 4) {
                            break;
                        }
                    }
                }
                else if (choice == 2) {
                    manager managerAccess = new manager(connection);
                    while(true) {
                        print("\nWelcome Manager!");
                        print("Please select your choice:");
                        print("1. Add Menu Item");
                        print("2. Generate Bill");
                        print("3. Change Order Status");
                        print("4. Process Payment");
                        print("5. View total bills of the day");
                        print("6. Back to Main Menu");
                        int managerChoice = sc.nextInt();

                        if (managerChoice == 1) {
                            managerAccess.addMenuItem();
                        }
                        else if (managerChoice == 2) {
                            managerAccess.GenerateBill();
                        }
                        else if (managerChoice == 4) {
                            managerAccess.payBill();
                        }
                        else if (managerChoice == 3) {
                            managerAccess.changeOrderStatus();
                        }
                        else if (managerChoice == 5) {
                            managerAccess.viewTotalBills();
                        }
                        else if (managerChoice == 6) {
                            break;
                        }
                    }
                }
                else if (choice == 3) {
                    print("Thank you for using Restaurant Billing System!");
                    break;
                }
            }
        } 
        catch (Exception e) {
            print("Error: " + e.getMessage());
            e.printStackTrace();
        } 
        finally {
            try {
                if (statement != null) statement.close();
                if (connection != null) connection.close();
                sc.close();
            } 
            catch (SQLException se) {
                se.printStackTrace();
            }
        }
    }
}
