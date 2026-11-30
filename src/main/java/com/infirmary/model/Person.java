package com.infirmary.model;

import java.util.Objects;
import java.time.LocalDate;

public class Person {
    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private String contactNumber;

    //constructor
    public Person(String firstName, String lastName, LocalDate birthDate, String contactNumber) {
        this.firstName = Objects.requireNonNull(firstName, "First name is required");
        this.lastName = Objects.requireNonNull(lastName, "Last name is required");
        this.birthDate = Objects.requireNonNull(birthDate, "Birth date is required");
        this.contactNumber = Objects.requireNonNull(contactNumber, "Contact number is required");
    }

    //getters
    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    //setters
    public void setFirstName(String firstName) {
        this.firstName = Objects.requireNonNull(firstName, "First name is required");
    }

    public void setLastName(String lastName) {
        this.lastName = Objects.requireNonNull(lastName, "Last name is required");
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = Objects.requireNonNull(birthDate, "Birth date is required");
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = Objects.requireNonNull(contactNumber, "Contact number is required");
    }
}
