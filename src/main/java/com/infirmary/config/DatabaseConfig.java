package com.infirmary.config;

public class DatabaseConfig {

    private static final String URL = environmentOrDefault(
            "DB_URL", "jdbc:postgresql://localhost:5432/infirmary_db");
    private static final String USER = environmentOrDefault("DB_USER", "postgres");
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

    private static String environmentOrDefault(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    private DatabaseConfig() {

    }

}
