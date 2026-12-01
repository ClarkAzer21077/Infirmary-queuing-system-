package com.infirmary.service;

import com.infirmary.model.User;
import com.infirmary.repository.UserRepository;
import com.infirmary.util.PasswordUtil;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    private AuthenticationService authenticationService;

    private final String password = "TestPassword123";

    private User testUser;

    @BeforeEach
    void setUp() {
        authenticationService = new AuthenticationService(userRepository);

        String passwordHash = PasswordUtil.hashPassword(password);

        testUser = new User(1, "teststaff", passwordHash);
    }

    @Test
    void shouldAuthenticateWithCorrectCredentials() throws SQLException {
        when(userRepository.findByUsername("teststaff"))
                .thenReturn(Optional.of(testUser));

        Optional<User> result =
                authenticationService.authenticate("teststaff", password);

        assertTrue(result.isPresent());
        assertEquals("teststaff", result.get().getUsername());
    }

    @Test
    void shouldRejectIncorrectPassword() throws SQLException {
        when(userRepository.findByUsername("teststaff"))
                .thenReturn(Optional.of(testUser));

        Optional<User> result =
                authenticationService.authenticate("teststaff", "WrongPassword");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectUnknownUsername() throws SQLException {
        when(userRepository.findByUsername("unknown"))
                .thenReturn(Optional.empty());

        Optional<User> result =
                authenticationService.authenticate("unknown", password);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectEmptyCredentials() throws SQLException {
        Optional<User> result =
                authenticationService.authenticate("", "");

        assertTrue(result.isEmpty());

        verifyNoInteractions(userRepository);
    }
}