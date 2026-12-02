package com.infirmary.view.components;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;

import com.infirmary.view.gateway.AppointmentRecord;
import com.infirmary.view.gateway.AppointmentStatus;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;

/** Table of appointments: date/time, patient, doctor, status, and edit/delete buttons. */
public class AppointmentTable extends RecordTable<AppointmentRecord> {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MM/dd/yy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    public AppointmentTable(Consumer<AppointmentRecord> onEdit, Consumer<AppointmentRecord> onDelete) {
        super(onEdit, onDelete);
        getStyleClass().add("appointment-table");

        TableColumn<AppointmentRecord, LocalDateTime> when = new TableColumn<>("Date/Time");
        when.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getDateTime()));
        when.setCellFactory(col -> new TableCell<AppointmentRecord, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : DATE.format(item) + "\n" + TIME.format(item));
            }
        });
        place(when, 0.16, true);

        addTextColumn("Patient", 0.24, false, a -> a.getPatient().getName());
        addTextColumn("Doctor", 0.24, false, a -> a.getDoctor().getName());

        TableColumn<AppointmentRecord, AppointmentStatus> status = new TableColumn<>("Status");
        status.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getStatus()));
        status.setCellFactory(col -> new TableCell<AppointmentRecord, AppointmentStatus>() {
            @Override
            protected void updateItem(AppointmentStatus item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("status-cell", "status-done", "status-ongoing", "status-pending");
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.name());
                    getStyleClass().addAll("status-cell", "status-" + item.name().toLowerCase());
                }
            }
        });
        place(status, 0.14, true);

        addActionColumn(0.12);
        setEmptyMessage("No appointments found.");
    }

    @Override
    public String describe(AppointmentRecord row) {
        return "the appointment of " + row.getPatient().getName() + " with " + row.getDoctor().getName();
    }
}
