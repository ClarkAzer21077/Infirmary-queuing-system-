package com.infirmary.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DoctorTest {

    @Test
    void shouldCreateDoctorSuccessfully() {

        Doctor doctor = new Doctor(
            1,
            "Maria",
            "Santos",
            LocalDate.of(1985, 3, 12),
            "09123456789",
            "Cardiology"
        );

        assertEquals(1, doctor.getDoctorId());
        assertEquals("Maria", doctor.getFirstName());
        assertEquals("Santos", doctor.getLastName());
        assertEquals("Cardiology", doctor.getSpecialization());
    }

    @Test
    void shouldRejectNullSpecialization() {

        assertThrows(NullPointerException.class, () -> {
            new Doctor(
                1,
                "Maria",
                "Santos",
                LocalDate.of(1985, 3, 12),
                "09123456789",
                null
            );
        });
    }
}