package com.infirmary.model;

import java.util.Objects;
import java.time.LocalDate;
import java.time.LocalTime;
import com.infirmary.scheduling.Schedulable;

public class Appointment implements Schedulable {
    private int appointmentId;
    private LocalDate appointmentDate;
    private LocalTime appointmentTime;
    private Doctor doctor;
    private Patient patient;
    private AppointmentStatus status;
    private PriorityLevel priorityLevel;

    // constructor
    public Appointment(int appointmentId, Patient patient, Doctor doctor, LocalDate appointmentDate, LocalTime appointmentTime, AppointmentStatus status, PriorityLevel priorityLevel) {
        this.appointmentId = appointmentId;
        this.patient = Objects.requireNonNull(patient, "Patient is required");
        this.doctor = Objects.requireNonNull(doctor, "Doctor is required");
        this.appointmentDate = Objects.requireNonNull(appointmentDate, "Appointment date is required");
        this.appointmentTime = Objects.requireNonNull(appointmentTime, "Appointment time is required");
        this.status = Objects.requireNonNull(status, "Appointment status is required");
        this.priorityLevel = Objects.requireNonNull(priorityLevel, "Priority level is required");
    }

    //scheduling methods
    @Override
    public void schedule(LocalDate date, LocalTime time) {
        this.appointmentDate = Objects.requireNonNull(date, "Appointment date is required");
        this.appointmentTime = Objects.requireNonNull(time, "Appointment time is required");
    }

    @Override
    public void cancel() {
        this.status = AppointmentStatus.CANCELLED;
    }

    // getters
    public int getAppointmentId() {
        return appointmentId;
    }

    public Patient getPatient() {
        return patient;
    }
    
    public Doctor getDoctor() {
        return doctor;
    }

    public LocalDate getAppointmentDate() {
        return appointmentDate;
    }

    public LocalTime getAppointmentTime() {
        return appointmentTime;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public PriorityLevel getPriorityLevel() {
        return priorityLevel;
    }

    // setters
    public void setAppointmentId(int appointmentId) {
        this.appointmentId = appointmentId;
    }

    public void setPatient(Patient patient) {
        this.patient = Objects.requireNonNull(patient, "Patient is required");
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = Objects.requireNonNull(doctor, "Doctor is required");
    }

    public void setAppointmentDate(LocalDate appointmentDate) {
        this.appointmentDate = Objects.requireNonNull(appointmentDate, "Appointment date is required");
    }

    public void setAppointmentTime(LocalTime appointmentTime) {
        this.appointmentTime = Objects.requireNonNull(appointmentTime, "Appointment time is required");
    }

    public void setStatus(AppointmentStatus status) {
        this.status = Objects.requireNonNull(status, "Appointment status is required");
    }

    public void setPriorityLevel(PriorityLevel priorityLevel) {
        this.priorityLevel = Objects.requireNonNull(priorityLevel, "Priority level is required");
    }
}