package com.nutribite.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Singleton class for managing the MySQL database connection.
 * Ensures a single connection instance is reused throughout the application.
 */
public class DatabaseConnection {

    private static final Logger LOGGER = Logger.getLogger(DatabaseConnection.class.getName());

    // ── Connection parameters ────────────────────────────────────────────────
    private static final String DB_HOST = "localhost";
    private static final String DB_PORT = "3306";
    private static final String DB_NAME = "nutribite_db";
    private static final String DB_USER = "root";
    private static final String DB_PASS = ""; // Change to your MySQL root password

    private static final String URL =
        "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME
        + "?useSSL=false"
        + "&serverTimezone=Asia/Kolkata"
        + "&allowPublicKeyRetrieval=true"
        + "&useUnicode=true"
        + "&characterEncoding=UTF-8"
        + "&autoReconnect=true";

    // ── Singleton instance ───────────────────────────────────────────────────
    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() {
        connect();
    }

    /**
     * Returns the singleton instance of DatabaseConnection.
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Establishes the MySQL connection.
     */
    private void connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(URL, DB_USER, DB_PASS);
            LOGGER.info("✓ Database connection established: " + DB_NAME);
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "MySQL JDBC Driver not found!", e);
            throw new RuntimeException(
                "MySQL JDBC Driver not found. Ensure mysql-connector-j is in the classpath.\n" + e.getMessage()
            );
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Cannot connect to database!", e);
            throw new RuntimeException(
                "Cannot connect to MySQL. Check that MySQL is running on " + DB_HOST + ":" + DB_PORT
                + "\nDatabase: " + DB_NAME + "\n" + e.getMessage()
            );
        }
    }

    /**
     * Returns the active connection, reconnecting if it was lost.
     */
    public Connection getConnection() {
        try {
            if (connection == null || !connection.isValid(3)) {
                LOGGER.warning("Connection lost – reconnecting...");
                connect();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Connection validation failed, reconnecting", e);
            connect();
        }
        return connection;
    }

    /**
     * Closes the database connection gracefully.
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                LOGGER.info("Database connection closed.");
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error while closing connection", e);
        }
    }

    /**
     * Returns the database name for logging/display purposes.
     */
    public static String getDatabaseName() {
        return DB_NAME;
    }
}
