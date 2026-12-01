package com.infirmary.repository;

import com.infirmary.database.DatabaseConnection;
import com.infirmary.model.Patient;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PatientRepository {

    // CREATE: Register a new patient
    public Patient save(Patient patient) throws SQLException {

        String sql = """
                INSERT INTO patients
                (first_name, last_name, birth_date, contact_number)
                VALUES (?, ?, ?, ?)
                RETURNING patient_id
                """;

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, patient.getFirstName());
            statement.setString(2, patient.getLastName());
            statement.setDate(3, Date.valueOf(patient.getBirthDate()));
            statement.setString(4, patient.getContactNumber());

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new Patient(
                        result.getInt("patient_id"),
                        patient.getFirstName(),
                        patient.getLastName(),
                        patient.getBirthDate(),
                        patient.getContactNumber()
                    );
                }
            }
        }

        throw new SQLException("Failed to register patient.");
    }

    // READ: Find a patient using their ID
    public Optional<Patient> findById(int patientId) throws SQLException {

        String sql = """
                SELECT * FROM patients
                WHERE patient_id = ?
                """;

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, patientId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(mapPatient(result));
                }
            }
        }

        return Optional.empty();
    }

    // READ: Retrieve all patients
    public List<Patient> findAll() throws SQLException {

        String sql = """
                SELECT * FROM patients
                ORDER BY patient_id
                """;

        List<Patient> patients = new ArrayList<>();

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {
            while (result.next()) {
                patients.add(mapPatient(result));
            }
        }

        return patients;
    }

    // UPDATE: Modify an existing patient
    public boolean update(Patient patient) throws SQLException {

        String sql = """
                UPDATE patients
                SET first_name = ?,
                    last_name = ?,
                    birth_date = ?,
                    contact_number = ?
                WHERE patient_id = ?
                """;

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, patient.getFirstName());
            statement.setString(2, patient.getLastName());
            statement.setDate(3, Date.valueOf(patient.getBirthDate()));
            statement.setString(4, patient.getContactNumber());
            statement.setInt(5, patient.getPatientId());

            return statement.executeUpdate() > 0;
        }
    }

    // DELETE: Remove a patient
    public boolean delete(int patientId) throws SQLException {

        String sql = """
                DELETE FROM patients
                WHERE patient_id = ?
                """;

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, patientId);

            return statement.executeUpdate() > 0;
        }
    }

    // Convert a database record into a Patient object
    private Patient mapPatient(ResultSet result) throws SQLException {

        return new Patient(
            result.getInt("patient_id"),
            result.getString("first_name"),
            result.getString("last_name"),
            result.getDate("birth_date").toLocalDate(),
            result.getString("contact_number")
        );
    }
}