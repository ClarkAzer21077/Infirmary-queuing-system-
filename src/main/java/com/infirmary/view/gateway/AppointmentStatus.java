package com.infirmary.view.gateway;

public enum AppointmentStatus {
    PENDING("Pending"),
    ONGOING("Ongoing"),
    DONE("Done");

    private final String label;

    AppointmentStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
