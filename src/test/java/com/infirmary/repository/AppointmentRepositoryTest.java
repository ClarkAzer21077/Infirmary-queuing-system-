package com.infirmary.repository;

import com.infirmary.model.Appointment;
import com.infirmary.model.AppointmentStatus;
import com.infirmary.model.Doctor;
import com.infirmary.model.Patient;
import com.infirmary.model.PriorityLevel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "RUN_DB_TESTS", matches = "true")
class AppointmentRepositoryTest {
    @BeforeAll
    static void requireTestDatabase() {
        DatabaseTestSupport.requireDedicatedTestDatabase();
    }

    @Test
    void shouldSaveFindUpdateAndDeleteAppointment() throws Exception {
        PatientRepository patients = new PatientRepository();
        DoctorRepository doctors = new DoctorRepository();
        AppointmentRepository appointments = new AppointmentRepository();
        Patient patient = patients.save(new Patient(
                0, "Test", "Patient", LocalDate.of(2000, 1, 1), "09000000000"
        ));

        try {
            Doctor doctor = doctors.save(new Doctor(
                    0, "Test", "Doctor", LocalDate.of(1980, 1, 1),
                    "09000000001", "General Medicine"
            ));

            try {
                LocalDate date = LocalDate.now().plusDays(1);
                LocalTime time = LocalTime.of(9, 30);
                Appointment appointment = appointments.save(new Appointment(
                        0, patient, doctor, date, time,
                        AppointmentStatus.PENDING, PriorityLevel.URGENT
                ));

                try {
                    int id = appointment.getAppointmentId();
                    assertTrue(id > 0);
                    Appointment loaded = appointments.findById(id).orElseThrow();
                    assertEquals(patient.getPatientId(), loaded.getPatient().getPatientId());
                    assertEquals(doctor.getDoctorId(), loaded.getDoctor().getDoctorId());
                    assertEquals(date, loaded.getAppointmentDate());
                    assertEquals(time, loaded.getAppointmentTime());
                    assertEquals(PriorityLevel.URGENT, loaded.getPriorityLevel());
                    assertTrue(appointments.findAll().stream()
                            .anyMatch(item -> item.getAppointmentId() == id));

                    Appointment conflictingSlot = new Appointment(
                            0, patient, doctor, date, time,
                            AppointmentStatus.PENDING, PriorityLevel.NORMAL
                    );
                    assertThrows(SQLException.class,
                            () -> appointments.save(conflictingSlot));

                    loaded.setStatus(AppointmentStatus.CONFIRMED);
                    assertTrue(appointments.update(loaded));
                    assertEquals(AppointmentStatus.CONFIRMED,
                            appointments.findById(id).orElseThrow().getStatus());
                    assertTrue(appointments.delete(id));
                    assertTrue(appointments.findById(id).isEmpty());
                } finally {
                    appointments.delete(appointment.getAppointmentId());
                }
            } finally {
                doctors.delete(doctor.getDoctorId());
            }
        } finally {
            patients.delete(patient.getPatientId());
        }
    }
}
