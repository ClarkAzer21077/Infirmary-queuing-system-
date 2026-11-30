package com.infirmary.model;

import java.util.Objects;

public class User {
    private int userId;
    private String username;
    private String passwordHash;

    // constructor
    public User(int userId, String username, String passwordHash) {
        this.userId = userId;
        this.username = Objects.requireNonNull(username, "Username is required");
        this.passwordHash = Objects.requireNonNull(passwordHash, "Password hash is required");
    }

    // getters
    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    // setters
    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setUsername(String username) {
        this.username = Objects.requireNonNull(username, "Username is required");
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = Objects.requireNonNull(passwordHash, "Password hash is required");
    }
}
