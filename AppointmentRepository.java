package com.infirmary.repository;

import com.infirmary.database.DatabaseConnection;
import com.infirmary.model.*;
import java.sql.*;
import java.util.*;

/** PostgreSQL persistence for appointments, including their patient and doctor. */
public class AppointmentRepository {
    private static final String SELECT = """
        SELECT a.*, p.first_name AS p_first, p.last_name AS p_last,
               p.birth_date AS p_birth, p.contact_number AS p_contact,
               d.first_name AS d_first, d.last_name AS d_last,
               d.birth_date AS d_birth, d.contact_number AS d_contact, d.specialization
        FROM appointments a JOIN patients p ON p.patient_id = a.patient_id
        JOIN doctors d ON d.doctor_id = a.doctor_id
        """;

    public Appointment save(Appointment a) throws SQLException {
        String sql = """
            INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, status, priority_level)
            VALUES (?, ?, ?, ?, ?, ?) RETURNING appointment_id
            """;
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            bind(s, a);
            try (ResultSet r = s.executeQuery()) {
                if (r.next()) return new Appointment(r.getInt(1), a.getPatient(), a.getDoctor(),
                    a.getAppointmentDate(), a.getAppointmentTime(), a.getStatus(), a.getPriorityLevel());
            }
        }
        throw new SQLException("Failed to save appointment.");
    }

    public Optional<Appointment> findById(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement s = c.prepareStatement(SELECT + " WHERE a.appointment_id = ?")) {
            s.setInt(1, id);
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? Optional.of(map(r)) : Optional.empty();
            }
        }
    }

    public List<Appointment> findAll() throws SQLException {
        List<Appointment> result = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement s = c.prepareStatement(SELECT + " ORDER BY a.appointment_date, a.appointment_time, a.appointment_id");
             ResultSet r = s.executeQuery()) {
            while (r.next()) result.add(map(r));
        }
        return result;
    }

    public boolean update(Appointment a) throws SQLException {
        String sql = """
            UPDATE appointments SET patient_id=?, doctor_id=?, appointment_date=?, appointment_time=?, status=?, priority_level=?
            WHERE appointment_id=?
            """;
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            bind(s, a);
            s.setInt(7, a.getAppointmentId());
            return s.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement s = c.prepareStatement("DELETE FROM appointments WHERE appointment_id = ?")) {
            s.setInt(1, id);
            return s.executeUpdate() == 1;
        }
    }

    private void bind(PreparedStatement s, Appointment a) throws SQLException {
        s.setInt(1, a.getPatient().getPatientId());
        s.setInt(2, a.getDoctor().getDoctorId());
        s.setObject(3, a.getAppointmentDate());
        s.setObject(4, a.getAppointmentTime());
        s.setString(5, a.getStatus().name());
        s.setString(6, a.getPriorityLevel().name());
    }

    private Appointment map(ResultSet r) throws SQLException {
        Patient p = new Patient(r.getInt("patient_id"), r.getString("p_first"), r.getString("p_last"),
            r.getDate("p_birth").toLocalDate(), r.getString("p_contact"));
        Doctor d = new Doctor(r.getInt("doctor_id"), r.getString("d_first"), r.getString("d_last"),
            r.getDate("d_birth").toLocalDate(), r.getString("d_contact"), r.getString("specialization"));
        return new Appointment(r.getInt("appointment_id"), p, d,
            r.getDate("appointment_date").toLocalDate(), r.getObject("appointment_time", java.time.LocalTime.class),
            AppointmentStatus.valueOf(r.getString("status")), PriorityLevel.valueOf(r.getString("priority_level")));
    }
}
