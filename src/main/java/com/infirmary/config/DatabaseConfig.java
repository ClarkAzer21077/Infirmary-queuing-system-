package com.infirmary.config;

public class DatabaseConfig {
    
    private static final String URL = "jdbc:postgresql://localhost:5432/infirmary_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = System.getenv("DB_PASSWORD"); // Fetching password from environment variable for security

    public static String getUrl() {
        return URL;
    }

    public static String getUser() {
        return USER;
    }

    public static String getPassword() {
        return PASSWORD;
    }

    private DatabaseConfig() {
        
    }

}
