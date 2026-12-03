package com.infirmary.repository;

import com.infirmary.database.DatabaseConnection;
import com.infirmary.model.User;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "RUN_DB_TESTS", matches = "true")
class UserRepositoryTest {

    @BeforeAll
    static void requireTestDatabase() {
        DatabaseTestSupport.requireDedicatedTestDatabase();
    }

    private UserRepository userRepository;
    private String testUsername;

    @BeforeEach
    void setUp() {
        userRepository = new UserRepository();
        testUsername = "test_" + UUID.randomUUID().toString().substring(0, 8);
    }

    @AfterEach
    void cleanUp() throws SQLException {
        String sql = "DELETE FROM users WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, testUsername);
            statement.executeUpdate();
        }
    }

    @Test
    void shouldSaveUser() throws SQLException {
        User user = new User(0, testUsername, "test_password_hash");

        User savedUser = userRepository.save(user);

        assertTrue(savedUser.getUserId() > 0);
        assertEquals(testUsername, savedUser.getUsername());
    }

    @Test
    void shouldFindUserByUsername() throws SQLException {
        User user = new User(0, testUsername, "test_password_hash");
        userRepository.save(user);

        Optional<User> result =
                userRepository.findByUsername(testUsername);

        assertTrue(result.isPresent());
        assertEquals(testUsername, result.get().getUsername());
        assertEquals("test_password_hash", result.get().getPasswordHash());
    }

    @Test
    void shouldReturnEmptyForUnknownUsername() throws SQLException {
        Optional<User> result =
                userRepository.findByUsername(testUsername);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindUserById() throws SQLException {
        User savedUser = userRepository.save(
                new User(0, testUsername, "test_password_hash"));

        Optional<User> result = userRepository.findById(savedUser.getUserId());

        assertTrue(result.isPresent());
        assertEquals(testUsername, result.get().getUsername());
    }

    @Test
    void shouldUpdateAndDeleteUser() throws SQLException {
        User savedUser = userRepository.save(
                new User(0, testUsername, "test_password_hash"));

        try {
            savedUser.setPasswordHash("updated_test_password_hash");
            assertTrue(userRepository.update(savedUser));
            assertEquals(
                    "updated_test_password_hash",
                    userRepository.findById(savedUser.getUserId())
                            .orElseThrow().getPasswordHash()
            );

            assertTrue(userRepository.delete(savedUser.getUserId()));
            assertTrue(userRepository.findById(savedUser.getUserId()).isEmpty());
        } finally {
            userRepository.delete(savedUser.getUserId());
        }
    }
}