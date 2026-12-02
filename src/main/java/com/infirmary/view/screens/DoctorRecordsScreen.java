package com.infirmary.view.screens;

import java.util.List;

import com.infirmary.view.gateway.ClinicException;
import com.infirmary.view.gateway.ClinicGateway;
import com.infirmary.view.gateway.PersonRecord;

/** Doctors page. */
public class DoctorRecordsScreen extends PersonRecordsScreen {
    private final ClinicGateway gateway;

    public DoctorRecordsScreen(ClinicGateway gateway) {
        super("Doctor");
        this.gateway = gateway;
        refresh();
    }

    @Override
    protected List<PersonRecord> loadAll() throws ClinicException {
        return gateway.getDoctors();
    }

    @Override
    protected void save(PersonRecord record) throws ClinicException {
        gateway.saveDoctor(record);
    }

    @Override
    protected void remove(String id) throws ClinicException {
        gateway.deleteDoctor(id);
    }
}
