package com.infirmary.model;

import java.util.Objects;
import java.time.LocalDate;

public class Patient extends Person {
    private int patientId;

    //constructor
    public Patient(int patientId, String firstName, String lastName, LocalDate birthDate, String contactNumber) {
        super(
            Objects.requireNonNull(firstName, "First name is required"),
            Objects.requireNonNull(lastName, "Last name is required"),
            Objects.requireNonNull(birthDate, "Birth date is required"),
            Objects.requireNonNull(contactNumber, "Contact number is required")
        );
        this.patientId = patientId;
    }

    //getter
    public int getPatientId() {
        return patientId;
    }

    //setter
    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }
}
