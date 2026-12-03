package com.infirmary.view.gateway;

import com.infirmary.repository.DatabaseTestSupport;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "RUN_DB_TESTS", matches = "true")
class JdbcClinicGatewayTest {
    @BeforeAll
    static void requireTestDatabase() {
        DatabaseTestSupport.requireDedicatedTestDatabase();
    }

    @Test
    void preservesUiRecordsAndMapsAppointmentStatuses() throws Exception {
        JdbcClinicGateway gateway = new JdbcClinicGateway();
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String patientName = "Test Patient " + suffix;
        String doctorName = "Test Doctor " + suffix;
        PersonRecord patientInput = new PersonRecord(
                null, patientName, 35, "Female", "Clinic Test Address");
        PersonRecord doctorInput = new PersonRecord(
                null, doctorName, 48, "Other", "Clinic Test Address");
        String patientId = null;
        String doctorId = null;
        String appointmentId = null;

        try {
            gateway.savePatient(patientInput);
            PersonRecord patient = gateway.getPatients().stream()
                    .filter(item -> item.getName().equals(patientName))
                    .findFirst().orElseThrow();
            patientId = patient.getId();
            String savedPatientId = patientId;
            assertEquals(35, patient.getAge());
            assertEquals("Female", patient.getGender());
            assertEquals("Clinic Test Address", patient.getAddress());

            gateway.saveDoctor(doctorInput);
            PersonRecord doctor = gateway.getDoctors().stream()
                    .filter(item -> item.getName().equals(doctorName))
                    .findFirst().orElseThrow();
            doctorId = doctor.getId();
            assertEquals(48, doctor.getAge());
            assertEquals("Other", doctor.getGender());

            LocalDateTime dateTime = LocalDate.now().plusDays(1).atTime(10, 15);
            gateway.saveAppointment(new AppointmentRecord(
                    null, dateTime, patient, doctor, AppointmentStatus.PENDING));
            AppointmentRecord saved = gateway.getAppointments().stream()
                    .filter(item -> item.getPatient().getId().equals(savedPatientId))
                    .findFirst().orElseThrow();
            appointmentId = saved.getId();
            String savedAppointmentId = appointmentId;
            assertEquals(AppointmentStatus.PENDING, saved.getStatus());
            assertEquals(dateTime, saved.getDateTime());
            assertEquals(patient.getName(), saved.getPatient().getName());
            assertEquals(doctor.getName(), saved.getDoctor().getName());

            gateway.saveAppointment(new AppointmentRecord(
                    savedAppointmentId, dateTime, patient, doctor, AppointmentStatus.ONGOING));
            assertEquals(AppointmentStatus.ONGOING, gateway.getAppointments().stream()
                    .filter(item -> item.getId().equals(savedAppointmentId))
                    .findFirst().orElseThrow().getStatus());

            assertThrows(ClinicException.class, () -> gateway.saveAppointment(
                    new AppointmentRecord(null, dateTime, patient, doctor, AppointmentStatus.PENDING)));
        } finally {
            if (appointmentId != null) {
                gateway.deleteAppointment(appointmentId);
            }
            if (patientId != null) {
                gateway.deletePatient(patientId);
            }
            if (doctorId != null) {
                gateway.deleteDoctor(doctorId);
            }
        }
    }
}
