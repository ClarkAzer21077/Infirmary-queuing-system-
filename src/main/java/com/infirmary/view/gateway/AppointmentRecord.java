package com.infirmary.view.gateway;

import java.time.LocalDateTime;

public class AppointmentRecord {
    private final String id;      // null or blank means "not saved yet"
    private final LocalDateTime dateTime;
    private final PersonRecord patient;
    private final PersonRecord doctor;
    private final AppointmentStatus status;

    public AppointmentRecord(String id, LocalDateTime dateTime, PersonRecord patient,
                             PersonRecord doctor, AppointmentStatus status) {
        this.id = id;
        this.dateTime = dateTime;
        this.patient = patient;
        this.doctor = doctor;
        this.status = status;
    }

    public String getId() { return id; }
    public LocalDateTime getDateTime() { return dateTime; }
    public PersonRecord getPatient() { return patient; }
    public PersonRecord getDoctor() { return doctor; }
    public AppointmentStatus getStatus() { return status; }

    public boolean isNew() {
        return id == null || id.trim().isEmpty();
    }
}
