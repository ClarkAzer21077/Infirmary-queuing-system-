package com.infirmary.model;

import java.util.Objects;
import java.time.LocalDate;

public class Doctor extends Person {
    private int doctorId;
    private String specialization;

    // constructor
    public Doctor(int doctorId, String firstName, String lastName, LocalDate birthDate, String contactNumber, String specialization) {
        this(doctorId, firstName, lastName, birthDate, contactNumber, specialization,
                null, null, null, null);
    }

    public Doctor(int doctorId, String firstName, String lastName, LocalDate birthDate,
                  String contactNumber, String specialization, String displayName,
                  Integer age, String gender, String address) {
        super(
            Objects.requireNonNull(firstName, "First name is  required"),
            Objects.requireNonNull(lastName, "Last name is required"),
            Objects.requireNonNull(birthDate, "Birth date is required"),
            Objects.requireNonNull(contactNumber,"Contact number is required"),
            displayName, age, gender, address
        );
        this.doctorId = doctorId;
        this.specialization = Objects.requireNonNull(specialization, "Specialization is required");
    }

    // getters
    public int getDoctorId() {
        return doctorId;
    }

    public String getSpecialization() {
        return specialization;
    }

    // setters
    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public void setSpecialization(String specialization) {
        this.specialization = Objects.requireNonNull(specialization, "Specialization is required");
    }
}
