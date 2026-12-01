package org.example.javafx_ui;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    //Manages the JDBC connection to the MySQL database.
    private static final String HOST = "cis3270db.mysql.database.azure.com";
    private static final String DATABASE = "group3";
    private static final String URL = "jdbc:mysql://" + HOST + ":3306/" + DATABASE + "?useSSL=true&requireSSL=true&serverTimezone=UTC";

    private static final String USER = "dbooker8";
    private static final String PASSWORD = "Deandre12$";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
