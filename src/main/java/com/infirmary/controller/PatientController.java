package com.infirmary.controller;

import com.infirmary.model.Patient;
import com.infirmary.repository.PatientRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class PatientController {

    private final PatientRepository patientRepository;

    public PatientController() {
        this.patientRepository = new PatientRepository();
    }

    public Patient registerPatient(Patient patient) throws SQLException {
        return patientRepository.save(patient);
    }

    public List<Patient> getAllPatients() throws SQLException {
        return patientRepository.findAll();
    }

    public Optional<Patient> getPatientById(int patientId)
            throws SQLException {
        return patientRepository.findById(patientId);
    }

    public boolean updatePatient(Patient patient) throws SQLException {
        return patientRepository.update(patient);
    }

    public boolean deletePatient(int patientId) throws SQLException {
        return patientRepository.delete(patientId);
    }
}