package com.infirmary.repository;

import com.infirmary.database.DatabaseConnection;
import com.infirmary.model.Appointment;
import com.infirmary.model.AppointmentStatus;
import com.infirmary.model.Doctor;
import com.infirmary.model.Patient;
import com.infirmary.model.PriorityLevel;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AppointmentRepository {
    private static final String SELECT = """
            SELECT a.*, p.first_name AS p_first, p.last_name AS p_last,
                   p.birth_date AS p_birth, p.contact_number AS p_contact,
                   p.full_name AS p_full_name, p.age AS p_age,
                   p.gender AS p_gender, p.address AS p_address,
                   d.first_name AS d_first, d.last_name AS d_last,
                   d.birth_date AS d_birth, d.contact_number AS d_contact,
                   d.specialization, d.full_name AS d_full_name,
                   d.age AS d_age, d.gender AS d_gender, d.address AS d_address
            FROM appointments a
            JOIN patients p ON p.patient_id = a.patient_id
            JOIN doctors d ON d.doctor_id = a.doctor_id
            """;

    public Appointment save(Appointment appointment) throws SQLException {
        String sql = """
                INSERT INTO appointments
                    (patient_id, doctor_id, appointment_date, appointment_time, status, priority_level)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING appointment_id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, appointment);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new Appointment(
                            result.getInt("appointment_id"),
                            appointment.getPatient(),
                            appointment.getDoctor(),
                            appointment.getAppointmentDate(),
                            appointment.getAppointmentTime(),
                            appointment.getStatus(),
                            appointment.getPriorityLevel()
                    );
                }
            }
        }

        throw new SQLException("Failed to save appointment.");
    }

    public Optional<Appointment> findById(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     SELECT + " WHERE a.appointment_id = ?")) {
            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public List<Appointment> findAll() throws SQLException {
        List<Appointment> appointments = new ArrayList<>();
        String sql = SELECT + """
                 ORDER BY a.appointment_date, a.appointment_time, a.appointment_id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                appointments.add(map(result));
            }
        }

        return appointments;
    }

    public boolean update(Appointment appointment) throws SQLException {
        String sql = """
                UPDATE appointments
                SET patient_id = ?, doctor_id = ?, appointment_date = ?,
                    appointment_time = ?, status = ?, priority_level = ?
                WHERE appointment_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, appointment);
            statement.setInt(7, appointment.getAppointmentId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM appointments WHERE appointment_id = ?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    private void bind(PreparedStatement statement, Appointment appointment) throws SQLException {
        statement.setInt(1, appointment.getPatient().getPatientId());
        statement.setInt(2, appointment.getDoctor().getDoctorId());
        statement.setObject(3, appointment.getAppointmentDate());
        statement.setObject(4, appointment.getAppointmentTime());
        statement.setString(5, appointment.getStatus().name());
        statement.setString(6, appointment.getPriorityLevel().name());
    }

    private Appointment map(ResultSet result) throws SQLException {
        Patient patient = new Patient(
                result.getInt("patient_id"),
                result.getString("p_first"),
                result.getString("p_last"),
                result.getDate("p_birth").toLocalDate(),
                result.getString("p_contact"),
                result.getString("p_full_name"),
                result.getObject("p_age", Integer.class),
                result.getString("p_gender"),
                result.getString("p_address")
        );
        Doctor doctor = new Doctor(
                result.getInt("doctor_id"),
                result.getString("d_first"),
                result.getString("d_last"),
                result.getDate("d_birth").toLocalDate(),
                result.getString("d_contact"),
                result.getString("specialization"),
                result.getString("d_full_name"),
                result.getObject("d_age", Integer.class),
                result.getString("d_gender"),
                result.getString("d_address")
        );

        return new Appointment(
                result.getInt("appointment_id"),
                patient,
                doctor,
                result.getDate("appointment_date").toLocalDate(),
                result.getObject("appointment_time", java.time.LocalTime.class),
                AppointmentStatus.valueOf(result.getString("status")),
                PriorityLevel.valueOf(result.getString("priority_level"))
        );
    }
}
