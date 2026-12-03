package com.infirmary.repository;

import com.infirmary.database.DatabaseConnection;
import com.infirmary.model.Doctor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DoctorRepository {

    // CREATE: Register a new doctor
    public Doctor save(Doctor doctor) throws SQLException {

        String sql = """
                INSERT INTO doctors
                (first_name, last_name, birth_date, contact_number, specialization,
                 full_name, age, gender, address)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING doctor_id
                """;

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, doctor.getFirstName());
            statement.setString(2, doctor.getLastName());
            statement.setDate(3, Date.valueOf(doctor.getBirthDate()));
            statement.setString(4, doctor.getContactNumber());
            statement.setString(5, doctor.getSpecialization());
            statement.setString(6, doctor.getDisplayName());
            statement.setObject(7, doctor.getAge(), Types.INTEGER);
            statement.setString(8, doctor.getGender());
            statement.setString(9, doctor.getAddress());

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new Doctor(
                        result.getInt("doctor_id"),
                        doctor.getFirstName(),
                        doctor.getLastName(),
                        doctor.getBirthDate(),
                        doctor.getContactNumber(),
                        doctor.getSpecialization(),
                        doctor.getDisplayName(),
                        doctor.getAge(),
                        doctor.getGender(),
                        doctor.getAddress()
                    );
                }
            }
        }

        throw new SQLException("Failed to register doctor.");
    }

    // READ: Find a doctor using their ID
    public Optional<Doctor> findById(int doctorId) throws SQLException {

        String sql = """
                SELECT * FROM doctors
                WHERE doctor_id = ?
                """;

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, doctorId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(mapDoctor(result));
                }
            }
        }

        return Optional.empty();
    }

    // READ: Retrieve all doctors
    public List<Doctor> findAll() throws SQLException {

        String sql = """
                SELECT * FROM doctors
                ORDER BY doctor_id
                """;

        List<Doctor> doctors = new ArrayList<>();

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {
            while (result.next()) {
                doctors.add(mapDoctor(result));
            }
        }

        return doctors;
    }

    // UPDATE: Modify an existing doctor
    public boolean update(Doctor doctor) throws SQLException {

        String sql = """
                UPDATE doctors
                SET first_name = ?,
                    last_name = ?,
                    birth_date = ?,
                    contact_number = ?,
                    specialization = ?,
                    full_name = ?,
                    age = ?,
                    gender = ?,
                    address = ?
                WHERE doctor_id = ?
                """;

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, doctor.getFirstName());
            statement.setString(2, doctor.getLastName());
            statement.setDate(3, Date.valueOf(doctor.getBirthDate()));
            statement.setString(4, doctor.getContactNumber());
            statement.setString(5, doctor.getSpecialization());
            statement.setString(6, doctor.getDisplayName());
            statement.setObject(7, doctor.getAge(), Types.INTEGER);
            statement.setString(8, doctor.getGender());
            statement.setString(9, doctor.getAddress());
            statement.setInt(10, doctor.getDoctorId());

            return statement.executeUpdate() > 0;
        }
    }

    // DELETE: Remove a doctor
    public boolean delete(int doctorId) throws SQLException {

        String sql = """
                DELETE FROM doctors
                WHERE doctor_id = ?
                """;

        try (
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, doctorId);

            return statement.executeUpdate() > 0;
        }
    }

    // Convert a database record into a Doctor object
    private Doctor mapDoctor(ResultSet result) throws SQLException {

        return new Doctor(
            result.getInt("doctor_id"),
            result.getString("first_name"),
            result.getString("last_name"),
            result.getDate("birth_date").toLocalDate(),
            result.getString("contact_number"),
            result.getString("specialization"),
            result.getString("full_name"),
            result.getObject("age", Integer.class),
            result.getString("gender"),
            result.getString("address")
        );
    }
}
