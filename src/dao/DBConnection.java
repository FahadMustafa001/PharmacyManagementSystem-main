package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = "jdbc:oracle:thin:@//localhost:1521/FREEPDB1";
    private static final String USER = "system";
    private static final String PASSWORD = "password";

    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        try {
            // Load Oracle JDBC Driver
          Class.forName("oracle.jdbc.OracleDriver");

            // Create connection only once
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }

        } catch (ClassNotFoundException e) {
            System.out.println("Oracle JDBC Driver Not Found! " + e);
            // Do not attempt to close `connection` here because it may be null.
            // Propagate a SQLException so callers can handle the failure.
            throw new SQLException("Oracle JDBC Driver not found", e);
        }

        return connection;
    }

    

}