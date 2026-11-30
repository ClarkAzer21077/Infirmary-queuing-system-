package com.infirmary.model;

import com.infirmary.scheduling.Schedulable;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentTest {

    private Patient createPatient() {
        return new Patient(
            1,
            "Juan",
            "Dela Cruz",
            LocalDate.of(2000, 5, 15),
            "09123456789"
        );
    }

    private Doctor createDoctor() {
        return new Doctor(
            1,
            "Maria",
            "Santos",
            LocalDate.of(1985, 3, 12),
            "09987654321",
            "Cardiology"
        );
    }

    @Test
    void shouldCreateAppointmentSuccessfully() {

        Appointment appointment = new Appointment(
            1,
            createPatient(),
            createDoctor(),
            LocalDate.of(2026, 12, 1),
            LocalTime.of(9, 30),
            AppointmentStatus.PENDING,
            PriorityLevel.NORMAL
        );

        assertEquals(1, appointment.getAppointmentId());
        assertEquals(AppointmentStatus.PENDING, appointment.getStatus());
        assertEquals(PriorityLevel.NORMAL, appointment.getPriorityLevel());
    }

    @Test
    void shouldUpdateAppointmentSchedule() {

        Appointment appointment = new Appointment(
            1,
            createPatient(),
            createDoctor(),
            LocalDate.of(2026, 12, 1),
            LocalTime.of(9, 30),
            AppointmentStatus.PENDING,
            PriorityLevel.NORMAL
        );

        appointment.schedule(
            LocalDate.of(2026, 12, 2),
            LocalTime.of(10, 30)
        );

        assertEquals(
            LocalDate.of(2026, 12, 2),
            appointment.getAppointmentDate()
        );

        assertEquals(
            LocalTime.of(10, 30),
            appointment.getAppointmentTime()
        );
    }

    @Test
    void shouldCancelAppointment() {

        Appointment appointment = new Appointment(
            1,
            createPatient(),
            createDoctor(),
            LocalDate.of(2026, 12, 1),
            LocalTime.of(9, 30),
            AppointmentStatus.PENDING,
            PriorityLevel.NORMAL
        );

        appointment.cancel();

        assertEquals(
            AppointmentStatus.CANCELLED,
            appointment.getStatus()
        );
    }

    @Test
    void shouldImplementSchedulableInterface() {
        Appointment appointment = new Appointment(
            1,
            createPatient(),
            createDoctor(),
            LocalDate.of(2026, 12, 1),
            LocalTime.of(9, 30),
            AppointmentStatus.PENDING,
            PriorityLevel.NORMAL
        );

        assertTrue(appointment instanceof Schedulable);
    }
}