package com.infirmary.repository;

import org.junit.jupiter.api.Assertions;

public final class DatabaseTestSupport {
    private DatabaseTestSupport() {
    }

    public static void requireDedicatedTestDatabase() {
        String url = System.getenv("DB_URL");
        Assertions.assertTrue(
                url != null && url.matches("jdbc:postgresql://[^/]+/infirmary_test_db(?:\\?.*)?"),
                "Set DB_URL to a dedicated infirmary_test_db database before running repository tests."
        );
        Assertions.assertTrue(
                System.getenv("DB_PASSWORD") != null && !System.getenv("DB_PASSWORD").isBlank(),
                "Set DB_PASSWORD before running repository tests."
        );
    }
}
