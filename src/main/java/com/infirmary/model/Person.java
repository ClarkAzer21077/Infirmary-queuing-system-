package com.infirmary.model;

import java.util.Objects;
import java.time.LocalDate;

public class Person {
    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private String contactNumber;
    private String displayName;
    private Integer age;
    private String gender;
    private String address;

    public Person(String firstName, String lastName, LocalDate birthDate, String contactNumber) {
        this(firstName, lastName, birthDate, contactNumber, null, null, null, null);
    }

    public Person(String firstName, String lastName, LocalDate birthDate, String contactNumber,
                  String displayName, Integer age, String gender, String address) {
        this.firstName = Objects.requireNonNull(firstName, "First name is required");
        this.lastName = Objects.requireNonNull(lastName, "Last name is required");
        this.birthDate = Objects.requireNonNull(birthDate, "Birth date is required");
        this.contactNumber = Objects.requireNonNull(contactNumber, "Contact number is required");
        this.displayName = displayName;
        this.age = age;
        this.gender = gender;
        this.address = address;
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

    public String getDisplayName() {
        return displayName;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public String getAddress() {
        return address;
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
