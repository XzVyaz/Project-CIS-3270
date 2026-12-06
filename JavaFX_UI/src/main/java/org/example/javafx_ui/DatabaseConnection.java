package org.example.javafx_ui;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Creates database connections from environment variables.
public class DatabaseConnection {

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");
        if (url == null || url.isBlank()) {
            throw new SQLException("Required environment variable DB_URL is not set.");
        }
        if (user == null || user.isBlank()) {
            throw new SQLException("Required environment variable DB_USER is not set.");
        }
        if (password == null || password.isBlank()) {
            throw new SQLException("Required environment variable DB_PASSWORD is not set.");
        }
        return DriverManager.getConnection(url, user, password);
    }
}
