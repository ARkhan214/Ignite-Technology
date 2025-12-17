package com.example.ignite.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseService {
    private static String dbUrl = "jdbc:postgresql://localhost:5432/ignite";
    private static String dbUser = "postgres";
    private static String dbPass = "1234";

    // Connection object to keep track of current session
    private static Connection connection = null;

    public static void setCredentials(String host, String port, String dbName, String user, String pass) {
        dbUrl = "jdbc:postgresql://" + host + ":" + port + "/" + dbName;
        dbUser = user;
        dbPass = pass;
    }

    // Returns the current connection or creates a new one
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(dbUrl, dbUser, dbPass);
        }
        return connection;
    }

    // Method to manually close the database connection
    public static void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean testConnection() {
        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass)) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}