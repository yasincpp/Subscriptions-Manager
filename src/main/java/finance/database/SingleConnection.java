package finance.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class SingleConnection {
    String db = "subscriptionmanagerdb";
    String user = "root";
    String pwd = "YOUR_PASSWORD_HERE";
    String url = "jdbc:mysql://localhost:3306/" + db;
    private static Connection connection = null;

    private SingleConnection() throws SQLException {
        connection = DriverManager.getConnection(url, user, pwd);
        System.out.println("Connection initialized successfully.");
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            new SingleConnection();
        }
        return connection;
    }
}
