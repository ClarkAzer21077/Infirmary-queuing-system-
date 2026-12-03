package com.infirmary.model;

import java.util.Objects;
import java.time.LocalDate;

public class Patient extends Person {
    private int patientId;

    //constructor
    public Patient(int patientId, String firstName, String lastName, LocalDate birthDate, String contactNumber) {
        this(patientId, firstName, lastName, birthDate, contactNumber, null, null, null, null);
    }

    public Patient(int patientId, String firstName, String lastName, LocalDate birthDate,
                   String contactNumber, String displayName, Integer age, String gender,
                   String address) {
        super(
                Objects.requireNonNull(firstName, "First name is required"),
                Objects.requireNonNull(lastName, "Last name is required"),
                Objects.requireNonNull(birthDate, "Birth date is required"),
                Objects.requireNonNull(contactNumber, "Contact number is required"),
                displayName, age, gender, address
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
