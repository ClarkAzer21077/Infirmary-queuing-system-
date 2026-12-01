package com.infirmary.service;

import com.infirmary.model.User;
import com.infirmary.repository.UserRepository;
import com.infirmary.util.PasswordUtil;

import java.sql.SQLException;
import java.util.Optional;

public class AuthenticationService {

    private final UserRepository userRepository;

    public AuthenticationService() {
        this(new UserRepository());
    }

    public AuthenticationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> authenticate(String username, String password)
            throws SQLException {

        if (username == null || username.isBlank()
                || password == null || password.isEmpty()) {
            return Optional.empty();
        }

        Optional<User> user =
                userRepository.findByUsername(username.trim());

        if (user.isEmpty()) {
            return Optional.empty();
        }

        boolean passwordMatches = PasswordUtil.verifyPassword(
                password,
                user.get().getPasswordHash()
        );

        return passwordMatches ? user : Optional.empty();
    }
}