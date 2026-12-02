package com.infirmary.view.components;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.infirmary.view.gateway.AppointmentRecord;
import com.infirmary.view.gateway.AppointmentStatus;
import com.infirmary.view.gateway.PersonRecord;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

/** Book or edit an appointment. Returns the record, or nothing if cancelled. */
public class AppointmentFormDialog extends Dialog<AppointmentRecord> {
    private final AppointmentRecord existing;
    private final ComboBox<PersonRecord> patientBox = new ComboBox<>();
    private final ComboBox<PersonRecord> doctorBox = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker();
    private final ComboBox<Integer> hourBox = new ComboBox<>();
    private final ComboBox<Integer> minuteBox = new ComboBox<>();
    private final ComboBox<String> periodBox = new ComboBox<>();
    private final ComboBox<AppointmentStatus> statusBox = new ComboBox<>();
    private final Label errorLabel = new Label();

    /** Pass null as existing to book a new appointment. */
    public AppointmentFormDialog(List<PersonRecord> patients, List<PersonRecord> doctors, AppointmentRecord existing) {
        this.existing = existing;
        setTitle(existing == null ? "New Appointment" : "Edit Appointment");
        setHeaderText(null);

        ButtonType saveType = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(saveType, ButtonType.CANCEL);

        patientBox.getItems().setAll(patients);
        doctorBox.getItems().setAll(doctors);
        patientBox.setPromptText("Select patient");
        doctorBox.setPromptText("Select doctor");
        patientBox.setPrefWidth(260);
        doctorBox.setPrefWidth(260);
        datePicker.setEditable(false);
        datePicker.setPrefWidth(160);

        for (int h = 1; h <= 12; h++) {
            hourBox.getItems().add(h);
        }
        for (int m = 0; m < 60; m++) {
            minuteBox.getItems().add(m);
        }
        minuteBox.setConverter(new StringConverter<Integer>() {
            @Override
            public String toString(Integer value) {
                return value == null ? "" : String.format("%02d", value);
            }

            @Override
            public Integer fromString(String text) {
                return Integer.valueOf(text);
            }
        });
        periodBox.getItems().addAll("AM", "PM");
        statusBox.getItems().addAll(AppointmentStatus.values());
        errorLabel.getStyleClass().add("form-error");
        errorLabel.setMaxWidth(340);

        if (existing == null) {
            datePicker.setValue(LocalDate.now());
            hourBox.setValue(9);
            minuteBox.setValue(0);
            periodBox.setValue("AM");
            statusBox.setValue(AppointmentStatus.PENDING);
        } else {
            select(patientBox, existing.getPatient());
            select(doctorBox, existing.getDoctor());
            LocalDateTime when = existing.getDateTime();
            datePicker.setValue(when.toLocalDate());
            int hour24 = when.getHour();
            hourBox.setValue(hour24 % 12 == 0 ? 12 : hour24 % 12);
            minuteBox.setValue(when.getMinute());
            periodBox.setValue(hour24 >= 12 ? "PM" : "AM");
            statusBox.setValue(existing.getStatus());
        }

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(10, 8, 0, 8));
        grid.addRow(0, new Label("Patient"), patientBox);
        grid.addRow(1, new Label("Doctor"), doctorBox);
        grid.addRow(2, new Label("Date"), datePicker);
        grid.addRow(3, new Label("Time"), new HBox(6, hourBox, new Label(":"), minuteBox, periodBox));
        grid.addRow(4, new Label("Status"), statusBox);
        grid.add(errorLabel, 0, 5, 2, 1);
        getDialogPane().setContent(grid);
        getDialogPane().getStylesheets().add(Theme.stylesheet());

        Node saveButton = getDialogPane().lookupButton(saveType);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            String problem = validate();
            if (problem != null) {
                errorLabel.setText(problem);
                event.consume();
            }
        });
        setResultConverter(button -> button == saveType ? build() : null);
        Platform.runLater(patientBox::requestFocus);
    }

    /** The lists hold fresh objects, so match by id instead of by reference. */
    private static void select(ComboBox<PersonRecord> box, PersonRecord target) {
        for (PersonRecord candidate : box.getItems()) {
            if (candidate.getId().equals(target.getId())) {
                box.setValue(candidate);
                return;
            }
        }
    }

    private String validate() {
        if (patientBox.getValue() == null) {
            return "Please select a patient.";
        }
        if (doctorBox.getValue() == null) {
            return "Please select a doctor.";
        }
        if (datePicker.getValue() == null) {
            return "Please pick a date.";
        }
        if (existing == null && datePicker.getValue().isBefore(LocalDate.now())) {
            return "A new appointment can't be set in the past.";
        }
        if (hourBox.getValue() == null || minuteBox.getValue() == null || periodBox.getValue() == null) {
            return "Please set the time.";
        }
        if (statusBox.getValue() == null) {
            return "Please choose a status.";
        }
        return null;
    }

    private AppointmentRecord build() {
        int hour24 = hourBox.getValue() % 12 + ("PM".equals(periodBox.getValue()) ? 12 : 0);
        LocalDateTime when = datePicker.getValue().atTime(hour24, minuteBox.getValue());
        return new AppointmentRecord(existing == null ? null : existing.getId(), when,
                patientBox.getValue(), doctorBox.getValue(), statusBox.getValue());
    }
}
