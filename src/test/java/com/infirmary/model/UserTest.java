package com.infirmary.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void shouldCreateUserSuccessfully() {

        User user = new User(
            1,
            "infirmary",
            "$2a$12$exampleHash"
        );

        assertEquals(1, user.getUserId());
        assertEquals("infirmary", user.getUsername());
        assertEquals("$2a$12$exampleHash", user.getPasswordHash());
    }

    @Test
    void shouldRejectNullUsername() {

        assertThrows(NullPointerException.class, () -> {
            new User(1, null, "exampleHash");
        });
    }

    @Test
    void shouldRejectNullPasswordHash() {

        assertThrows(NullPointerException.class, () -> {
            new User(1, "infirmary", null);
        });
    }
}
