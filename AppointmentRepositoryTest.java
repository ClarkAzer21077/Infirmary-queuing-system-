package com.infirmary.repository;

import com.infirmary.model.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.sql.SQLException;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "RUN_DB_TESTS", matches = "true")
class AppointmentRepositoryTest {
    @org.junit.jupiter.api.BeforeAll
    static void requireTestDatabase() {
        String url = System.getenv("DB_URL");
        org.junit.jupiter.api.Assertions.assertTrue(url != null && url.matches("jdbc:postgresql://[^/]+/infirmary_test_db(?:\\?.*)?"),
            "Set DB_URL to a dedicated infirmary_test_db database before running repository tests.");
    }

    @Test void shouldSaveFindUpdateAndDeleteAppointment() throws Exception {
        PatientRepository patients = new PatientRepository();
        DoctorRepository doctors = new DoctorRepository();
        AppointmentRepository repo = new AppointmentRepository();
        Patient p = patients.save(new Patient(0, "Test", "Patient", LocalDate.of(2000,1,1), "09000000000"));
        try {
            Doctor d = doctors.save(new Doctor(0,"Test","Doctor",LocalDate.of(1980,1,1),"09000000000","General Medicine"));
            try {
                LocalDate date = LocalDate.now().plusDays(1);
                Appointment a = repo.save(new Appointment(0,p,d,date,LocalTime.of(9,30),AppointmentStatus.PENDING,PriorityLevel.URGENT));
                int id = a.getAppointmentId();
                try {
                    assertTrue(id > 0);
                    Appointment loaded = repo.findById(id).orElseThrow();
                    assertEquals(p.getPatientId(),loaded.getPatient().getPatientId());
                    assertEquals(d.getDoctorId(),loaded.getDoctor().getDoctorId());
                    assertEquals(LocalDateTime.of(date,LocalTime.of(9,30)),loaded.getDateTime());
                    assertEquals(PriorityLevel.URGENT,loaded.getPriorityLevel());
                    assertTrue(repo.findAll().stream().anyMatch(x -> x.getAppointmentId()==id));
                    Appointment duplicate = new Appointment(0,p,d,date,LocalTime.of(9,30),AppointmentStatus.PENDING,PriorityLevel.NORMAL);
                    assertThrows(SQLException.class, () -> repo.save(duplicate));
                    loaded.setStatus(AppointmentStatus.ONGOING);
                    assertTrue(repo.update(loaded));
                    assertEquals(AppointmentStatus.ONGOING,repo.findById(id).orElseThrow().getStatus());
                    Appointment simultaneous = new Appointment(0,p,d,date,LocalTime.of(10,30),AppointmentStatus.ONGOING,PriorityLevel.NORMAL);
                    assertThrows(SQLException.class, () -> repo.save(simultaneous));
                    loaded.setStatus(AppointmentStatus.COMPLETED);
                    assertTrue(repo.update(loaded));
                    assertTrue(repo.delete(id));
                    assertTrue(repo.findById(id).isEmpty());
                } finally { repo.delete(id); }
            } finally { doctors.delete(d.getDoctorId()); }
        } finally { patients.delete(p.getPatientId()); }
    }
}
