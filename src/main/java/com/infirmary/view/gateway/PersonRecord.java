package com.infirmary.view.gateway;

/**
 * What the UI knows about a patient or a doctor. Both have the same columns on screen,
 * so one read-only class serves both. Edits create a new record with the same id.
 */
public class PersonRecord {
    private final String id;      // null or blank means "not saved yet"
    private final String name;
    private final int age;
    private final String gender;
    private final String address;

    public PersonRecord(String id, String name, int age, String gender, String address) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.address = address;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public String getAddress() { return address; }

    public boolean isNew() {
        return id == null || id.trim().isEmpty();
    }

    /** Used by combo boxes. */
    @Override
    public String toString() {
        return name;
    }
}
