package com.infirmary.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EnumTest {

    @Test
    void shouldContainAllAppointmentStatuses() {

        assertArrayEquals(
            new AppointmentStatus[] {
                AppointmentStatus.PENDING,
                AppointmentStatus.CONFIRMED,
                AppointmentStatus.COMPLETED,
                AppointmentStatus.CANCELLED
            },
            AppointmentStatus.values()
        );
    }

    @Test
    void shouldContainAllPriorityLevels() {

        assertArrayEquals(
            new PriorityLevel[] {
                PriorityLevel.NORMAL,
                PriorityLevel.URGENT,
                PriorityLevel.EMERGENCY
            },
            PriorityLevel.values()
        );
    }
}
