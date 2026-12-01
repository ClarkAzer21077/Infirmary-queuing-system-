package com.infirmary.view.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

public class Sidebar extends VBox {

    public Sidebar() {

        Button dashboardButton = new Button("Dashboard");
        Button patientsButton = new Button("Patients");
        Button appointmentsButton = new Button("Appointments");
        Button queueButton = new Button("Queue");
        Button recordsButton = new Button("Patient Records");

        styleButton(dashboardButton);
        styleButton(patientsButton);
        styleButton(appointmentsButton);
        styleButton(queueButton);
        styleButton(recordsButton);

        setSpacing(12);
        setPadding(new Insets(20));
        setAlignment(Pos.TOP_CENTER);
        setPrefWidth(200);

        setStyle("-fx-background-color: #20b1b1;");

        getChildren().addAll(
            dashboardButton,
            patientsButton,
            appointmentsButton,
            queueButton,
            recordsButton
        );
    }

    private void styleButton(Button button) {

        button.setMaxWidth(Double.MAX_VALUE);

        button.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-padding: 12px;" +
            "-fx-cursor: hand;"
        );
    }
}