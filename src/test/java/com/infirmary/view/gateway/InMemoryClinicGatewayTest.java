package com.infirmary.view.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class InMemoryClinicGatewayTest {
    @TempDir
    Path tempDir;

    @Test
    void keepsCreatedRecordsAfterGatewayIsReopened() throws Exception {
        Path dataFile = tempDir.resolve("clinic-data.bin");
        InMemoryClinicGateway firstRun = new InMemoryClinicGateway(dataFile);
        PersonRecord patient = new PersonRecord(null, "New Patient", 30, "Female", "Cavite");
        PersonRecord doctor = new PersonRecord(null, "New Doctor", 45, "Male", "Cavite");

        firstRun.savePatient(patient);
        firstRun.saveDoctor(doctor);
        PersonRecord savedPatient = firstRun.getPatients().get(firstRun.getPatients().size() - 1);
        PersonRecord savedDoctor = firstRun.getDoctors().get(firstRun.getDoctors().size() - 1);
        firstRun.saveAppointment(new AppointmentRecord(null, LocalDateTime.now().plusDays(1),
                savedPatient, savedDoctor, AppointmentStatus.PENDING));

        InMemoryClinicGateway afterRestart = new InMemoryClinicGateway(dataFile);

        assertEquals(savedPatient.getId(),
                afterRestart.getPatients().get(afterRestart.getPatients().size() - 1).getId());
        assertEquals(savedDoctor.getId(),
                afterRestart.getDoctors().get(afterRestart.getDoctors().size() - 1).getId());
        assertEquals(4, afterRestart.getAppointments().size());
        assertEquals(savedPatient.getId(),
                afterRestart.getAppointments().get(3).getPatient().getId());
        assertEquals(savedDoctor.getId(),
                afterRestart.getAppointments().get(3).getDoctor().getId());
    }
}
