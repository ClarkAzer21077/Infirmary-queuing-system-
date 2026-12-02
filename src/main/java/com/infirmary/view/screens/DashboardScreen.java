package com.infirmary.view.screens;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import com.infirmary.view.components.Icons;
import com.infirmary.view.components.Theme;
import com.infirmary.view.gateway.AppointmentRecord;
import com.infirmary.view.gateway.AppointmentStatus;
import com.infirmary.view.gateway.ClinicException;
import com.infirmary.view.gateway.ClinicGateway;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Home page: totals at the top and the list of appointments still to be done. */
public class DashboardScreen extends BaseScreen {
    private static final DateTimeFormatter WHEN =
            DateTimeFormatter.ofPattern("EEE, MMM d, yyyy 'at' h:mm a", Locale.ENGLISH);

    private final ClinicGateway gateway;
    private final Label patientCount = new Label("0");
    private final Label doctorCount = new Label("0");
    private final Label pendingCount = new Label("0");
    private final Label ongoingCount = new Label("0");
    private final Label doneCount = new Label("0");
    private final VBox upcomingList = new VBox(8);

    public DashboardScreen(ClinicGateway gateway) {
        super("Dashboard");
        this.gateway = gateway;
        setContent(buildBody());
        refresh();
    }

    private Node buildBody() {
        HBox patientsCard = card(Icons.PATIENTS, "Registered Patients:", patientCount);
        HBox doctorsCard = card(Icons.DOCTOR, "Registered Doctors:", doctorCount);

        VBox appointmentText = new VBox(2,
                caption("Pending Appointments:"), patientCountStyle(pendingCount),
                caption("Ongoing Appointments:"), patientCountStyle(ongoingCount),
                caption("Completed Appointments:"), patientCountStyle(doneCount));

        HBox appointmentsCard = new HBox(
                14, Icons.of(Icons.APPOINTMENTS, 54, Theme.NAVY), appointmentText);
        appointmentsCard.setAlignment(Pos.CENTER_LEFT);
        appointmentsCard.getStyleClass().add("stat-card");
        appointmentsCard.getStyleClass().add("depth-card");

        GridPane stats = new GridPane();
        stats.getStyleClass().add("stat-panel");
        stats.getStyleClass().add("depth-panel");
        stats.setHgap(14);
        stats.setVgap(14);

        ColumnConstraints half = new ColumnConstraints();
        half.setPercentWidth(50);
        stats.getColumnConstraints().addAll(half, half);

        for (HBox card : new HBox[] {patientsCard, doctorsCard, appointmentsCard}) {
            card.setMaxWidth(Double.MAX_VALUE);
            card.setMaxHeight(Double.MAX_VALUE);
        }

        stats.add(patientsCard, 0, 0);
        stats.add(doctorsCard, 0, 1);
        stats.add(appointmentsCard, 1, 0, 1, 2);

        Label heading = new Label("Upcoming Appointments:");
        heading.getStyleClass().add("upcoming-heading");

        ScrollPane scroll = new ScrollPane(upcomingList);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox upcoming = new VBox(8, heading, scroll);
        upcoming.getStyleClass().add("upcoming-panel");
        upcoming.getStyleClass().add("depth-panel");
        VBox.setVgrow(upcoming, Priority.ALWAYS);

        return new VBox(14, stats, upcoming);
    }

    @Override
    public void refresh() {
        try {
            List<AppointmentRecord> appointments = gateway.getAppointments();

            patientCount.setText(String.valueOf(gateway.getPatients().size()));
            doctorCount.setText(String.valueOf(gateway.getDoctors().size()));
            pendingCount.setText(String.valueOf(count(appointments, AppointmentStatus.PENDING)));
            ongoingCount.setText(String.valueOf(count(appointments, AppointmentStatus.ONGOING)));
            doneCount.setText(String.valueOf(count(appointments, AppointmentStatus.DONE)));

            showUpcoming(appointments);
        } catch (ClinicException e) {
            showError(e.getMessage());
        }
    }

    private void showUpcoming(List<AppointmentRecord> appointments) {
        List<AppointmentRecord> open = new ArrayList<>();

        for (AppointmentRecord a : appointments) {
            if (a.getStatus() != AppointmentStatus.DONE) {
                open.add(a);
            }
        }

        open.sort(Comparator.comparing(AppointmentRecord::getDateTime));

        upcomingList.getChildren().clear();

        if (open.isEmpty()) {
            Label none = new Label("No upcoming appointments.");
            none.getStyleClass().add("upcoming-empty");
            upcomingList.getChildren().add(none);
            return;
        }

        for (AppointmentRecord a : open) {
            Label main = new Label(
                    a.getPatient().getName() + " - " + a.getDoctor().getName());
            main.getStyleClass().add("upcoming-main");

            Label sub = new Label(WHEN.format(a.getDateTime()));
            sub.getStyleClass().add("upcoming-sub");

            Label status = new Label(a.getStatus().name());
            status.getStyleClass().addAll(
                    "status-cell",
                    "status-" + a.getStatus().name().toLowerCase());

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox row = new HBox(
                    12,
                    Icons.of(Icons.USER, 30, Theme.NAVY),
                    new VBox(2, main, sub),
                    spacer,
                    status);

            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("upcoming-row");
            upcomingList.getChildren().add(row);
        }
    }

    private static int count(
            List<AppointmentRecord> appointments,
            AppointmentStatus status) {
        int total = 0;

        for (AppointmentRecord a : appointments) {
            if (a.getStatus() == status) {
                total++;
            }
        }

        return total;
    }

    private static HBox card(String iconPath, String captionText, Label value) {
        HBox card = new HBox(
                14,
                Icons.of(iconPath, 54, Theme.NAVY),
                new VBox(0, caption(captionText), patientCountStyle(value)));

        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("stat-card");
        card.getStyleClass().add("depth-card");

        return card;
    }

    private static Label caption(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("stat-caption");
        return label;
    }

    private static Label patientCountStyle(Label value) {
        value.getStyleClass().add("stat-number");
        return value;
    }
}