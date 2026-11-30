package com.infirmary.service;

import com.infirmary.model.*;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class AppointmentServiceTest {

    private final AppointmentService service = new AppointmentService();

    private Patient createPatient() {
        return new Patient(
            1, "Juan", "Dela Cruz",
            LocalDate.of(2000, 5, 15),
            "09123456789"
        );
    }

    private Doctor createDoctor() {
        return new Doctor(
            1, "Maria", "Santos",
            LocalDate.of(1985, 3, 12),
            "09987654321",
            "Cardiology"
        );
    }

    private Appointment createAppointment() {
        return service.createAppointment(
            1,
            createPatient(),
            createDoctor(),
            LocalDate.of(2026, 12, 1),
            LocalTime.of(9, 30),
            PriorityLevel.NORMAL
        );
    }

    @Test
    void shouldCreateAppointment() {
        Appointment appointment = createAppointment();

        assertNotNull(appointment);
        assertEquals(AppointmentStatus.PENDING, appointment.getStatus());
    }

    @Test
    void shouldRescheduleAppointment() {
        Appointment appointment = createAppointment();

        service.rescheduleAppointment(
            appointment,
            LocalDate.of(2026, 12, 2),
            LocalTime.of(10, 30)
        );

        assertEquals(LocalDate.of(2026, 12, 2), appointment.getAppointmentDate());
        assertEquals(LocalTime.of(10, 30), appointment.getAppointmentTime());
    }

    @Test
    void shouldCancelAppointment() {
        Appointment appointment = createAppointment();

        service.cancelAppointment(appointment);

        assertEquals(AppointmentStatus.CANCELLED, appointment.getStatus());
    }

    @Test
    void shouldUpdateAppointmentStatus() {
        Appointment appointment = createAppointment();

        service.updateAppointmentStatus(
            appointment,
            AppointmentStatus.CONFIRMED
        );

        assertEquals(AppointmentStatus.CONFIRMED, appointment.getStatus());
    }
}
