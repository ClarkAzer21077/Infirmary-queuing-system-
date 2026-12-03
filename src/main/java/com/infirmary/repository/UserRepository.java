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

    public Optional<User> findById(int id) throws SQLException {
        String sql = """
                SELECT user_id, username, password_hash
                FROM users
                WHERE user_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(new User(
                            result.getInt("user_id"),
                            result.getString("username"),
                            result.getString("password_hash")
                    ));
                }
            }
        }

        return Optional.empty();
    }

    public boolean update(User user) throws SQLException {
        String sql = """
                UPDATE users
                SET username = ?, password_hash = ?
                WHERE user_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPasswordHash());
            statement.setInt(3, user.getUserId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }
}