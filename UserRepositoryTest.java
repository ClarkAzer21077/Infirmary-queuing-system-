package com.infirmary.repository;

import com.infirmary.database.DatabaseConnection;
import com.infirmary.model.User;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable(named = "RUN_DB_TESTS", matches = "true")
class UserRepositoryTest {
    @org.junit.jupiter.api.BeforeAll
    static void requireTestDatabase() {
        String url = System.getenv("DB_URL");
        org.junit.jupiter.api.Assertions.assertTrue(url != null && url.matches("jdbc:postgresql://[^/]+/infirmary_test_db(?:\\?.*)?"),
            "Set DB_URL to a dedicated infirmary_test_db database before running repository tests.");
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
    void shouldUpdateAndDeleteUser() throws SQLException {
        User user = userRepository.save(new User(0, testUsername, "test_hash"));
        try {
            assertEquals(testUsername, userRepository.findById(user.getUserId()).orElseThrow().getUsername());
            user.setPasswordHash("new_test_hash");
            assertTrue(userRepository.update(user));
            assertEquals("new_test_hash", userRepository.findById(user.getUserId()).orElseThrow().getPasswordHash());
            assertTrue(userRepository.delete(user.getUserId()));
            assertTrue(userRepository.findById(user.getUserId()).isEmpty());
        } finally { userRepository.delete(user.getUserId()); }
    }
}