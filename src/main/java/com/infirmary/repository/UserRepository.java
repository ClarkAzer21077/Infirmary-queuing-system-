package com.infirmary.repository;

import com.infirmary.database.DatabaseConnection;
import com.infirmary.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserRepository {

    public User save(User user) throws SQLException {
        String sql = """
                INSERT INTO users (username, password_hash)
                VALUES (?, ?)
                RETURNING user_id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPasswordHash());

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new User(
                            result.getInt("user_id"),
                            user.getUsername(),
                            user.getPasswordHash()
                    );
                }
            }
        }

        throw new SQLException("Failed to save user.");
    }

    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = """
                SELECT user_id, username, password_hash
                FROM users
                WHERE username = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    User user = new User(
                            result.getInt("user_id"),
                            result.getString("username"),
                            result.getString("password_hash")
                    );

                    return Optional.of(user);
                }
            }
        }

        return Optional.empty();
    }
}