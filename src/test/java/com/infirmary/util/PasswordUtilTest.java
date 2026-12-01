package com.infirmary.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {

    @Test
    void shouldVerifyCorrectPassword() {
        String password = "TestPassword123";
        String hash = PasswordUtil.hashPassword(password);

        assertTrue(PasswordUtil.verifyPassword(password, hash));
    }

    @Test
    void shouldRejectIncorrectPassword() {
        String hash = PasswordUtil.hashPassword("TestPassword123");

        assertFalse(PasswordUtil.verifyPassword("WrongPassword", hash));
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {
        String password = "TestPassword123";

        String hash1 = PasswordUtil.hashPassword(password);
        String hash2 = PasswordUtil.hashPassword(password);

        assertNotEquals(hash1, hash2);
    }

    @Test
    void shouldRejectMalformedHash() {
        assertFalse(
                PasswordUtil.verifyPassword("TestPassword123", "invalid-hash")
        );
    }
}