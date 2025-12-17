import java.sql.*;
import java.util.Scanner;

public class test {
    // initialising the jdbc sql server
    static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";
    static final String DB_URL = "jdbc:mysql://localhost:3306/companydb";

    // Database credentials
    static final String user = "root";
    static final String password = "Grezgarv#7";

    public static void main(String args[]) {
        Connection connection = null;
        Statement statement = null;
        Scanner scanner = new Scanner(System.in);

        try {

            //INSERT INTO EMPLOYEE AND ASSIGN PROJECT COMMANDS
            //***********************/

            Class.forName(JDBC_DRIVER);
            System.out.println("Connecting to database...");
            connection = DriverManager.getConnection(DB_URL, user, password);
            connection.setAutoCommit(false);
            System.out.println("Creating statement...");
            statement = connection.createStatement();

            String sql_query_one;

            System.out.println("Enter employee details:");
            System.out.print("SSN: ");
            String ssn = scanner.nextLine();
            System.out.print("First Name: ");
            String fname = scanner.nextLine();
            System.out.print("Middle Name: ");
            String minit = scanner.nextLine();
            System.out.print("Last Name: ");
            String lname = scanner.nextLine();
            System.out.print("Birth Date: ");
            String bdate = scanner.nextLine();
            System.out.print("Address: ");
            String address = scanner.nextLine();
            System.out.print("Sex: ");
            String sex = scanner.nextLine();
            System.out.print("Salary: ");
            String salary = scanner.nextLine();
            System.out.print("Super SSN: ");
            String super_ssn = scanner.nextLine();
            System.out.print("Department Number: ");
            String dno = scanner.nextLine();
            
            sql_query_one = "INSERT INTO employee (ssn, fname, minit, lname, bdate, address, sex, salary, super_ssn, dno) " +
                           "VALUES ('" + ssn + "', '" + fname + "', '" + minit + "', '" + lname + "', '" +
                           bdate + "', '" + address + "', '" + sex + "', " + salary + ", '" + super_ssn + "', " + dno + ")";

            int rowsAffected = statement.executeUpdate(sql_query_one);
            System.out.println(rowsAffected + " employee record(s) inserted successfully");

            String sql_query_two;

            System.out.println("Enter works_on details: ");
            System.out.println("Enter project id: ");
            String pid = scanner.nextLine();
            System.out.println("Enter hours: ");
            String hours = scanner.nextLine();
            int hours1 = Integer.parseInt(hours);

            sql_query_two = "INSERT INTO works_on (essn, pno, hours)" + "VALUES('" + ssn + "', '" + pid + "', " + hours + ")";
            int rowsAffected1 = statement.executeUpdate(sql_query_two);
            if (hours1 > 0) {
                connection.commit();
                System.out.println(rowsAffected1 + " works_on record(s) inserted successfully.");
            }
            else {
                connection.rollback();
                System.out.println("Transaction rolled back due to invalid number of hours");
            }


            // INSERT INTO EMPLOYEE AND PROJECT COMMANDS ENDS
            //***********************/

            // DEPENDENTS REPORT COMMAND STARTS
            //***********************/

            String sql_query_three = "SELECT e.fname, e.lname, d.dependent_name, d.relationship, e.ssn from employee e inner join dependent d on e.ssn = d.essn order by e.ssn";
            ResultSet rs = statement.executeQuery(sql_query_three);

            String currentEmployeessn = null;
            String currentEmployeeFullName = "";
            int employeecnt = 0;
            int dependentcnt = 0;

            while (rs.next()) {
                String ssn1 = rs.getString("ssn");
                String fname1 = rs.getString("fname");
                String lname1 = rs.getString("lname");
                String dependent_name = rs.getString("dependent_name");
                String relationship = rs.getString("relationship");
                String employeeFullName = fname1 + " " + lname1;
                
                // Check if this is a new employee
                if (!ssn1.equals(currentEmployeessn)) {
                    // If not the first employee, print separator
                    if (currentEmployeessn != null) {
                        System.out.println("* * * *");
                    }
                    
                    employeecnt++;
                    currentEmployeessn = ssn1;
                    currentEmployeeFullName = employeeFullName;
                    dependentcnt = 1;
                    System.out.println("* * * *");
                    System.out.printf("Employee#%d full name: %s%n", employeecnt, currentEmployeeFullName);
                } else {
                    dependentcnt++;
                }
                
                System.out.printf("Dependent #%d : %s (%s)%n", dependentcnt, dependent_name, relationship);
            }

            // Print final separator if any employees were processed
            if (currentEmployeessn != null) {
                System.out.println("* * * *");
            }

            rs.close();
            statement.close();
            connection.close();
            // DEPENDENTS REPORT COMMAND ENDS
            //************************/

            // Print the result set
            System.out.println("Employee and works_on records inserted successfully!");



        }
        catch (SQLException se) {
            // Handle errors for JDBC
            se.printStackTrace();
            // Roll back the transaction if something goes wrong
            try {
                if (connection != null) {
                    connection.rollback();
                }
            } catch (SQLException se2) {
                se2.printStackTrace();
            }
        } catch (Exception e) {
            // Handle errors for Class.forName
            e.printStackTrace();
        } finally {
            // Finally block used to close resources
            try {
                if (statement != null) {
                    statement.close();
                }
            } catch (SQLException se2) {
                // Nothing we can do
            }
            try {
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException se) {
                se.printStackTrace();
            }
            if (scanner != null) {
                scanner.close();
            }
            System.out.println("Goodbye!");
        }
    }
}
