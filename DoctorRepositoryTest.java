package com.infirmary.repository;

import com.infirmary.model.Doctor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "RUN_DB_TESTS", matches = "true")
class DoctorRepositoryTest {
    @org.junit.jupiter.api.BeforeAll
    static void requireTestDatabase() {
        String url = System.getenv("DB_URL");
        org.junit.jupiter.api.Assertions.assertTrue(url != null && url.matches("jdbc:postgresql://[^/]+/infirmary_test_db(?:\\?.*)?"),
            "Set DB_URL to a dedicated infirmary_test_db database before running repository tests.");
    }

    @Test void shouldSaveFindUpdateAndDeleteDoctor() throws Exception {
        DoctorRepository repo = new DoctorRepository();
        Doctor doctor = repo.save(new Doctor(0, "Test", "Doctor", LocalDate.of(1980, 1, 1), "09000000000", "General Medicine"));
        int id = doctor.getDoctorId();
        try {
            assertTrue(id > 0);
            assertEquals("General Medicine", repo.findById(id).orElseThrow().getSpecialization());
            assertTrue(repo.findAll().stream().anyMatch(d -> d.getDoctorId() == id));
            doctor.setSpecialization("Family Medicine");
            assertTrue(repo.update(doctor));
            assertEquals("Family Medicine", repo.findById(id).orElseThrow().getSpecialization());
            assertTrue(repo.delete(id));
            assertTrue(repo.findById(id).isEmpty());
        } finally { repo.delete(id); }
    }
}
