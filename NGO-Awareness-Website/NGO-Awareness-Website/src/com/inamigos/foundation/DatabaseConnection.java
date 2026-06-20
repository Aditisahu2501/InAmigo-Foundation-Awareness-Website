package com.inamigos.foundation;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection
 * ------------------
 * Centralized utility for obtaining a JDBC connection to the
 * InAmigos Foundation MySQL database. Used by VolunteerServlet
 * and ContactServlet to persist form submissions.
 *
 * NOTE: Update DB_URL, DB_USER, and DB_PASSWORD to match your
 * local/production database environment before deployment.
 */
public class DatabaseConnection {

    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DB_URL = "jdbc:mysql://localhost:3306/inamigos_foundation?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Aditi!@2501";

    private DatabaseConnection() {
        // utility class — prevent instantiation
    }

    /**
     * Opens and returns a new database connection.
     * Caller is responsible for closing the connection (use try-with-resources).
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DB_DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found on classpath.", e);
        }
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    /**
     * Creates the required tables if they do not already exist.
     * Can be called once at application startup.
     */
    public static void initializeSchema() {
        String volunteerTable = "CREATE TABLE IF NOT EXISTS volunteers (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "full_name VARCHAR(150) NOT NULL," +
                "email VARCHAR(150) NOT NULL," +
                "phone VARCHAR(15) NOT NULL," +
                "area_of_interest VARCHAR(100)," +
                "message TEXT," +
                "submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";

        String contactTable = "CREATE TABLE IF NOT EXISTS contact_messages (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "name VARCHAR(150) NOT NULL," +
                "email VARCHAR(150) NOT NULL," +
                "message TEXT NOT NULL," +
                "submitted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";

        try (Connection conn = getConnection();
             java.sql.Statement stmt = conn.createStatement()) {
            stmt.execute(volunteerTable);
            stmt.execute(contactTable);
        } catch (SQLException e) {
            System.err.println("Schema initialization failed: " + e.getMessage());
        }
    }
}
