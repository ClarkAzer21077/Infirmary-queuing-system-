package com.infirmary.view.screens;

import java.util.List;
import java.util.Optional;

import com.infirmary.view.components.AppointmentFormDialog;
import com.infirmary.view.components.AppointmentTable;
import com.infirmary.view.components.CustomButton;
import com.infirmary.view.components.Dialogs;
import com.infirmary.view.components.Icons;
import com.infirmary.view.gateway.AppointmentRecord;
import com.infirmary.view.gateway.AppointmentStatus;
import com.infirmary.view.gateway.ClinicException;
import com.infirmary.view.gateway.ClinicGateway;
import com.infirmary.view.gateway.PersonRecord;

import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

/** Appointments page: search, filter by status, book, edit and delete. */
public class AppointmentManagementScreen extends BaseScreen {
    private static final String ALL = "All statuses";

    private final ClinicGateway gateway;
    private final AppointmentTable table;
    private final TextField searchField = new TextField();
    private final ComboBox<String> statusFilter = new ComboBox<>();

    public AppointmentManagementScreen(ClinicGateway gateway) {
        super("Appointments");
        this.gateway = gateway;
        table = new AppointmentTable(this::onEdit, this::onDelete);

        searchField.setPromptText("Search...");
        searchField.getStyleClass().add("search-field");
        searchField.setPrefWidth(190);
        searchField.textProperty().addListener((obs, oldText, newText) -> applyFilter());

        statusFilter.getItems().add(ALL);
        for (AppointmentStatus status : AppointmentStatus.values()) {
            statusFilter.getItems().add(status.getLabel());
        }
        statusFilter.setValue(ALL);
        statusFilter.getStyleClass().add("filter-box");
        statusFilter.valueProperty().addListener((obs, oldValue, newValue) -> applyFilter());

        CustomButton newButton = new CustomButton("New Appointment", Icons.PLUS, CustomButton.Kind.PRIMARY);
        newButton.setOnAction(e -> onNew());

        statusFilter.setPrefWidth(150);
        getToolbar().getChildren().addAll(keepSize(searchField), keepSize(statusFilter), keepSize(newButton));
        setContent(table);
        refresh();
    }

    @Override
    public void refresh() {
        try {
            table.setRecords(gateway.getAppointments());
        } catch (ClinicException e) {
            showError(e.getMessage());
        }
    }

    private void applyFilter() {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        String status = statusFilter.getValue();
        table.setFilter(a -> {
            boolean statusOk = status == null || ALL.equals(status) || a.getStatus().getLabel().equals(status);
            boolean textOk = query.isEmpty()
                    || a.getPatient().getName().toLowerCase().contains(query)
                    || a.getDoctor().getName().toLowerCase().contains(query)
                    || a.getId().toLowerCase().contains(query);
            return statusOk && textOk;
        });
    }

    private void onNew() {
        showForm(null);
    }

    private void onEdit(AppointmentRecord record) {
        showForm(record);
    }

    private void showForm(AppointmentRecord existing) {
        List<PersonRecord> patients;
        List<PersonRecord> doctors;
        try {
            patients = gateway.getPatients();
            doctors = gateway.getDoctors();
        } catch (ClinicException e) {
            showError(e.getMessage());
            return;
        }
        if (patients.isEmpty() || doctors.isEmpty()) {
            Dialogs.info(owner(), "Register at least one patient and one doctor before booking an appointment.");
            return;
        }
        AppointmentFormDialog dialog = new AppointmentFormDialog(patients, doctors, existing);
        if (owner() != null) {
            dialog.initOwner(owner());
        }
        Optional<AppointmentRecord> result = dialog.showAndWait();
        result.ifPresent(this::saveRecord);
    }

    private void saveRecord(AppointmentRecord record) {
        boolean isNew = record.isNew();
        try {
            gateway.saveAppointment(record);
            refresh();
            showNotice(isNew ? "Appointment booked." : "Appointment updated.");
        } catch (ClinicException e) {
            showError(e.getMessage());
        }
    }

    private void onDelete(AppointmentRecord record) {
        if (!confirm("Delete " + table.describe(record) + "? This can't be undone.")) {
            return;
        }
        try {
            gateway.deleteAppointment(record.getId());
            refresh();
            showNotice("Appointment deleted.");
        } catch (ClinicException e) {
            showError(e.getMessage());
        }
    }
}
