package com.infirmary.repository;

import com.infirmary.model.Patient;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "RUN_DB_TESTS", matches = "true")
class PatientRepositoryTest {

    @BeforeAll
    static void requireTestDatabase() {
        DatabaseTestSupport.requireDedicatedTestDatabase();
    }

    private final PatientRepository repository = new PatientRepository();

    private final List<Integer> createdPatientIds = new ArrayList<>();

    private Patient createPatient() {
        return new Patient(
            0,
            "Juan",
            "Dela Cruz",
            LocalDate.of(2000, 5, 15),
            "09123456789"
        );
    }

    private Patient saveTestPatient() throws SQLException {
        Patient savedPatient = repository.save(createPatient());
        createdPatientIds.add(savedPatient.getPatientId());
        return savedPatient;
    }

    @AfterEach
    void cleanUp() throws SQLException {
        for (int patientId : createdPatientIds) {
            repository.delete(patientId);
        }

        createdPatientIds.clear();
    }

    @Test
    void shouldSavePatient() throws SQLException {

        Patient savedPatient = saveTestPatient();

        assertNotNull(savedPatient);
        assertTrue(savedPatient.getPatientId() > 0);
        assertEquals("Juan", savedPatient.getFirstName());
    }

    @Test
    void shouldFindPatientById() throws SQLException {

        Patient savedPatient = saveTestPatient();

        Optional<Patient> result =
                repository.findById(savedPatient.getPatientId());

        assertTrue(result.isPresent());
        assertEquals(
            savedPatient.getPatientId(),
            result.get().getPatientId()
        );
    }

    @Test
    void shouldFindAllPatients() throws SQLException {

        Patient savedPatient = saveTestPatient();

        List<Patient> patients = repository.findAll();

        assertNotNull(patients);
        assertTrue(
            patients.stream().anyMatch(
                patient -> patient.getPatientId()
                        == savedPatient.getPatientId()
            )
        );
    }

    @Test
    void shouldUpdatePatient() throws SQLException {

        Patient savedPatient = saveTestPatient();

        savedPatient.setFirstName("Pedro");

        boolean updated = repository.update(savedPatient);

        assertTrue(updated);

        Optional<Patient> result =
                repository.findById(savedPatient.getPatientId());

        assertTrue(result.isPresent());
        assertEquals("Pedro", result.get().getFirstName());
    }

    @Test
    void shouldDeletePatient() throws SQLException {

        Patient savedPatient = saveTestPatient();

        boolean deleted =
                repository.delete(savedPatient.getPatientId());

        assertTrue(deleted);

        Optional<Patient> result =
                repository.findById(savedPatient.getPatientId());

        assertFalse(result.isPresent());

        createdPatientIds.remove(
            Integer.valueOf(savedPatient.getPatientId())
        );
    }
}
