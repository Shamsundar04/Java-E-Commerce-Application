package com.ecommerce;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Manages the connection to the Oracle database.
 * Ensures that only one connection instance is created.
 */
public class DatabaseManager {

    // --- Database Connection Details ---
    // Replace with your Oracle DB connection details
    private static final String DB_URL = "jdbc:oracle:thin:@localhost:1521:xe";
    private static final String DB_USER = "C##RAM";
    private static final String DB_PASSWORD = "ram1234";

    private static Connection connection = null;

    // Private constructor to prevent instantiation
    private DatabaseManager() {}

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Register the Oracle JDBC driver
                Class.forName("oracle.jdbc.driver.OracleDriver");
                // Establish the connection
                connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("Database connection established successfully.");
            } catch (ClassNotFoundException e) {
                System.err.println("Oracle JDBC Driver not found.");
                e.printStackTrace();
                throw new SQLException("JDBC Driver not found.", e);
            } catch (SQLException e) {
                System.err.println("Failed to connect to the database.");
                e.printStackTrace();
                throw e; // Re-throw the exception to be handled by the caller
            }
        }
        return connection;
    }

    /**
     * Closes the database connection if it is open.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                System.err.println("Failed to close the database connection.");
                e.printStackTrace();
            }
        }
    }
}
