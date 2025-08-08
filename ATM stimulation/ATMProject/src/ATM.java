import java.util.*;
import java.sql.*;
public class ATM{
   

    public static Connection connect() {
    Connection conn = null;
    try {
        // Connect to SQLite database file
        Class.forName("org.sqlite.JDBC");

        String url = "jdbc:sqlite:atm.db";  // Relative path
        conn = DriverManager.getConnection(url);
        System.out.println("Connected to SQLite database.");
         } catch (ClassNotFoundException e) {
        System.out.println("SQLite JDBC driver not found.");
        e.printStackTrace();
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }
    return conn;
}

public static void createUserTable() {
    String sql = "CREATE TABLE IF NOT EXISTS users (" +
                 "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                 "pin TEXT NOT NULL," +
                 "balance REAL" +
                 ");";

    try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
        stmt.execute(sql);
        System.out.println("User table ensured.");
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }
}
public static double getBalance(String pin) {
    String sql = "SELECT balance FROM users WHERE pin = ?";
    try (Connection conn = connect();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, pin);
        ResultSet rs = pstmt.executeQuery();
        if (rs.next()) {
            return rs.getDouble("balance");
        }
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }
    return -1; // Not found
}
public static void updateBalance(String pin, double newBalance) {
    String sql = "UPDATE users SET balance = ? WHERE pin = ?";
    try (Connection conn = connect();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setDouble(1, newBalance);
        pstmt.setString(2, pin);
        pstmt.executeUpdate();
        System.out.println("Balance updated in database.");
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }
}
public static void insertUserIfNotExists(String pin, double initialBalance) {
    String checkSql = "SELECT COUNT(*) FROM users WHERE pin = ?";
    String insertSql = "INSERT INTO users(pin, balance) VALUES(?, ?)";
    try (Connection conn = connect();
         PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
        checkStmt.setString(1, pin);
        ResultSet rs = checkStmt.executeQuery();
        if (rs.next() && rs.getInt(1) == 0) {
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, pin);
                insertStmt.setDouble(2, initialBalance);
                insertStmt.executeUpdate();
                System.out.println("New user inserted.");
            }
        }
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }
}
public static boolean validatePin(String pin) {
    String sql = "SELECT COUNT(*) FROM users WHERE pin = ?";
    try (Connection conn = connect();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        pstmt.setString(1, pin);
        ResultSet rs = pstmt.executeQuery();
        return rs.next() && rs.getInt(1) > 0;
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }
    return false;
}

public static void main(String args[]) {
    Scanner sc = new Scanner(System.in);
    createUserTable(); // Ensure table is always created before usage

    System.out.print("Enter your PIN: ");
    String inputPin = sc.nextLine();

    if (validatePin(inputPin)) {
        System.out.println("Log in Successful!");
        showMenu(sc, inputPin);
    } else {
        System.out.print("New user? Enter Y to register or any other key to exit: ");
        String ch = sc.next();
        if (ch.equalsIgnoreCase("Y")) {
            System.out.print("Enter initial deposit amount: ");
            double initialBalance = sc.nextDouble();
            insertUserIfNotExists(inputPin, initialBalance);
            System.out.println("Account created successfully!");
            showMenu(sc, inputPin);
        } else {
            System.out.println("Invalid PIN. Exiting...");
        }
    }

    sc.close();
}



    
      

    
    public static void showMenu(Scanner sc,String pin) 
    {
        while(true)
        {
            System.out.println("\nATM Menu:");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");

            int choice=sc.nextInt();
            double balance=getBalance(pin);

            switch (choice) {
                case 1:
                System.out.println("Your balance is: Rs "+balance);
                    
                    break;
                case 2:
                System.out.println("Enter amount to deposit: ");
                double dep=sc.nextDouble();
                balance+=dep;
                updateBalance(pin, balance);
                System.out.println("Amout deposited: "+dep);
                break;
                case 3:
                System.out.print("Enter amount to withdraw: ");
                    double wd = sc.nextDouble();
                    if (wd <= balance) {
                        balance -= wd;
                        updateBalance(pin, balance);
                        System.out.println("Withdrawn ₹" + wd);
                    } else {
                        System.out.println("Insufficient balance!");
                    }
                    break;
                case 4:
                    System.out.println("Thank you for using the ATM!");
                    return;
            
                default:
                 System.out.println("Invalid option. Try again.");
                    
            }
        }
    }
}
