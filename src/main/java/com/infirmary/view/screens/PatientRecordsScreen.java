package com.infirmary.view.screens;

import java.util.List;

import com.infirmary.view.gateway.ClinicException;
import com.infirmary.view.gateway.ClinicGateway;
import com.infirmary.view.gateway.PersonRecord;

/** Patients page. */
public class PatientRecordsScreen extends PersonRecordsScreen {
    private final ClinicGateway gateway;

    public PatientRecordsScreen(ClinicGateway gateway) {
        super("Patient");
        this.gateway = gateway;
        refresh();
    }

    @Override
    protected List<PersonRecord> loadAll() throws ClinicException {
        return gateway.getPatients();
    }

    @Override
    protected void save(PersonRecord record) throws ClinicException {
        gateway.savePatient(record);
    }

    @Override
    protected void remove(String id) throws ClinicException {
        gateway.deletePatient(id);
    }
}
