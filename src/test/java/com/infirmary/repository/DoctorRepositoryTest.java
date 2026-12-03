package com.infirmary.repository;

import com.infirmary.model.Doctor;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "RUN_DB_TESTS", matches = "true")
class DoctorRepositoryTest {
    @BeforeAll
    static void requireTestDatabase() {
        DatabaseTestSupport.requireDedicatedTestDatabase();
    }

    @Test
    void shouldSaveFindUpdateAndDeleteDoctor() throws Exception {
        DoctorRepository repository = new DoctorRepository();
        Doctor doctor = repository.save(new Doctor(
                0, "Test", "Doctor", LocalDate.of(1980, 1, 1),
                "09000000000", "General Medicine"
        ));

        try {
            int id = doctor.getDoctorId();
            assertTrue(id > 0);
            assertEquals("General Medicine", repository.findById(id)
                    .orElseThrow().getSpecialization());
            assertTrue(repository.findAll().stream()
                    .anyMatch(item -> item.getDoctorId() == id));

            doctor.setSpecialization("Family Medicine");
            assertTrue(repository.update(doctor));
            assertEquals("Family Medicine", repository.findById(id)
                    .orElseThrow().getSpecialization());
            assertTrue(repository.delete(id));
            assertTrue(repository.findById(id).isEmpty());
        } finally {
            repository.delete(doctor.getDoctorId());
        }
    }
}
