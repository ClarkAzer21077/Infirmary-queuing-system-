package com.infirmary.view.gateway;

import java.util.List;

/**
 * Everything the screens need from the rest of the system, in one place.
 *
 * The screens depend on this interface rather than a specific persistence backend.
 * JdbcClinicGateway connects the UI to PostgreSQL; InMemoryClinicGateway remains
 * available for local demos and tests.
 *
 * Save methods: a record with no id is created, a record with an id is updated.
 * Every method may throw ClinicException; the UI shows its message in an alert.
 */
public interface ClinicGateway {

    /** Returns the name to show in "Welcome, ...!" or throws if the login is wrong. */
    String login(String username, String password) throws ClinicException;

    List<PersonRecord> getPatients() throws ClinicException;
    void savePatient(PersonRecord patient) throws ClinicException;
    void deletePatient(String id) throws ClinicException;

    List<PersonRecord> getDoctors() throws ClinicException;
    void saveDoctor(PersonRecord doctor) throws ClinicException;
    void deleteDoctor(String id) throws ClinicException;

    List<AppointmentRecord> getAppointments() throws ClinicException;
    void saveAppointment(AppointmentRecord appointment) throws ClinicException;
    void deleteAppointment(String id) throws ClinicException;
}
