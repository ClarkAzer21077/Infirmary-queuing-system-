package com.infirmary.database;

import com.infirmary.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    public static Connection getConnection() throws SQLException {

        String url = DatabaseConfig.getUrl();
        String user = DatabaseConfig.getUser();
        String password = DatabaseConfig.getPassword();

        if (password == null || password.isBlank()) {
            throw new SQLException("Database password is not configured. Please set the DB_PASSWORD first.");
        }

        return DriverManager.getConnection(url, user, password);
    }
}
