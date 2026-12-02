package com.infirmary.view.gateway;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Demo backend that keeps everything in memory so the UI can be run and tested
 * alone.
 * Replace with a gateway that calls the real services. Demo login: admin /
 * admin123.
 */
public class InMemoryClinicGateway implements ClinicGateway {

    private final List<PersonRecord> patients = new ArrayList<>();
    private final List<PersonRecord> doctors = new ArrayList<>();
    private final List<AppointmentRecord> appointments = new ArrayList<>();
    private int patientCounter = 0;
    private int doctorCounter = 0;
    private int appointmentCounter = 0;

    public InMemoryClinicGateway() {
        try {
            savePatient(new PersonRecord(null, "Miguel Anselmo", 19, "Male", "Tanza, Cavite"));
            savePatient(new PersonRecord(null, "Gabriela Nave", 20, "Female", "Indang, Cavite"));
            savePatient(new PersonRecord(null, "Ashtoinne Turingan", 21, "Male", "Trece Martires, Cavite"));
            saveDoctor(new PersonRecord(null, "Dr. Gwayne B. Nueva", 34, "Female", "Silang, Cavite"));
            saveDoctor(new PersonRecord(null, "Dr. Samuel Jacob Saclolo", 41, "Male", "Tagaytay, Cavite"));
            saveDoctor(new PersonRecord(null, "Dr. Azer Marayag", 38, "Male", "Dasmarinas, Cavite"));
            LocalDate today = LocalDate.now();
            saveAppointment(new AppointmentRecord(null, today.atTime(14, 55), patients.get(0), doctors.get(0),
                    AppointmentStatus.DONE));
            saveAppointment(new AppointmentRecord(null, today.atTime(15, 24), patients.get(1), doctors.get(1),
                    AppointmentStatus.ONGOING));
            saveAppointment(new AppointmentRecord(null, today.atTime(15, 45), patients.get(2), doctors.get(2),
                    AppointmentStatus.PENDING));
        } catch (ClinicException e) {
            throw new IllegalStateException("Demo data is invalid", e);
        }
    }

    @Override
    public String login(String username, String password) throws ClinicException {
        if ("admin".equals(username) && "admin123".equals(password)) {
            return "Admin";
        }
        throw new ClinicException("Incorrect username or password.");
    }

    // ---- patients ----
    @Override
    public List<PersonRecord> getPatients() {
        return new ArrayList<>(patients);
    }

    @Override
    public void savePatient(PersonRecord p) throws ClinicException {
        if (p.isNew()) {
            patientCounter++;
            patients.add(new PersonRecord(String.format("P-%03d", patientCounter),
                    p.getName(), p.getAge(), p.getGender(), p.getAddress()));
        } else {
            replace(patients, p);
        }
    }

    @Override
    public void deletePatient(String id) throws ClinicException {
        for (AppointmentRecord a : appointments) {
            if (a.getPatient().getId().equals(id)) {
                throw new ClinicException("This patient still has appointments. Delete those first.");
            }
        }
        patients.removeIf(p -> p.getId().equals(id));
    }

    // ---- doctors ----
    @Override
    public List<PersonRecord> getDoctors() {
        return new ArrayList<>(doctors);
    }

    @Override
    public void saveDoctor(PersonRecord d) throws ClinicException {
        if (d.isNew()) {
            doctorCounter++;
            doctors.add(new PersonRecord(String.format("D-%03d", doctorCounter),
                    d.getName(), d.getAge(), d.getGender(), d.getAddress()));
        } else {
            replace(doctors, d);
        }
    }

    @Override
    public void deleteDoctor(String id) throws ClinicException {
        for (AppointmentRecord a : appointments) {
            if (a.getDoctor().getId().equals(id)) {
                throw new ClinicException("This doctor still has appointments. Delete those first.");
            }
        }
        doctors.removeIf(d -> d.getId().equals(id));
    }

    // ---- appointments ----
    @Override
    public List<AppointmentRecord> getAppointments() {
        return new ArrayList<>(appointments);
    }

    @Override
    public void saveAppointment(AppointmentRecord a) throws ClinicException {
        for (AppointmentRecord other : appointments) {
            boolean sameRecord = !a.isNew() && other.getId().equals(a.getId());
            if (!sameRecord && other.getDoctor().getId().equals(a.getDoctor().getId())
                    && other.getDateTime().equals(a.getDateTime())) {
                throw new ClinicException(a.getDoctor().getName() + " already has an appointment at that time.");
            }
        }
        if (a.isNew()) {
            appointmentCounter++;
            appointments.add(new AppointmentRecord(String.format("A-%03d", appointmentCounter),
                    a.getDateTime(), a.getPatient(), a.getDoctor(), a.getStatus()));
        } else {
            for (int i = 0; i < appointments.size(); i++) {
                if (appointments.get(i).getId().equals(a.getId())) {
                    appointments.set(i, a);
                    return;
                }
            }
            throw new ClinicException("That appointment no longer exists.");
        }
    }

    @Override
    public void deleteAppointment(String id) {
        appointments.removeIf(a -> a.getId().equals(id));
    }

    private void replace(List<PersonRecord> list, PersonRecord updated) throws ClinicException {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(updated.getId())) {
                list.set(i, updated);
                return;
            }
        }
        throw new ClinicException("That record no longer exists.");
    }
}
