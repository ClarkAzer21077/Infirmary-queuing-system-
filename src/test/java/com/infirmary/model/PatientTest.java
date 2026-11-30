package com.infirmary.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PatientTest {

    @Test
    void shouldCreatePatientSuccessfully() {

        Patient patient = new Patient(
            1,
            "Juan",
            "Dela Cruz",
            LocalDate.of(2000, 5, 15),
            "09123456789"
        );

        assertEquals(1, patient.getPatientId());
        assertEquals("Juan", patient.getFirstName());
        assertEquals("Dela Cruz", patient.getLastName());
    }

    @Test
    void shouldRejectNullFirstName() {

        assertThrows(NullPointerException.class, () -> {
            new Patient(
                1,
                null,
                "Dela Cruz",
                LocalDate.of(2000, 5, 15),
                "09123456789"
            );
        });
    }
}
