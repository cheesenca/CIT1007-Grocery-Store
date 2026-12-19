package com.grocery.app.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    
    private static DBConnection instance;

    private final String url;
    private final String user;
    private final String password;
    private Connection connection;

    // Prevent instantiation outside the class
    private DBConnection() throws SQLException {
        Properties props = new Properties();
        try (InputStream in = new FileInputStream("config.properties")) {
            props.load(in);
        } catch (IOException e) {
            System.err.println("Error loading database configuration: " + e.getMessage());
        }
        url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/grocery_store");
        user = props.getProperty("db.user", "root");
        password = props.getProperty("db.password", "");
        connection = DriverManager.getConnection(url, user, password);
    } 

    // Provide access to the singleton instance
    public static synchronized DBConnection getInstance() throws SQLException {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    // Get the database connection
    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed() || !connection.isValid(2)) {
            connection = DriverManager.getConnection(url, user, password);
        }
        return connection;
    }
}