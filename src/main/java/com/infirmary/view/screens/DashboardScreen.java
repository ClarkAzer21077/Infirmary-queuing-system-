package com.infirmary.view.screens;

import com.infirmary.view.components.Header;
import com.infirmary.view.components.Sidebar;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class DashboardScreen extends BorderPane {

    public DashboardScreen() {

        Header header = new Header("Dashboard");
        Sidebar sidebar = new Sidebar();

        Label welcomeLabel = new Label("Welcome to the Infirmary System");
        Label descriptionLabel = new Label(
            "Manage patients, appointments, and queues."
        );

        welcomeLabel.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #3b9f8e;"
        );

        descriptionLabel.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #249791;"
        );

        VBox content = new VBox(
            12,
            welcomeLabel,
            descriptionLabel
        );

        content.setAlignment(Pos.TOP_LEFT);
        content.setPadding(new Insets(30));

        setTop(header);
        setLeft(sidebar);
        setCenter(content);

        setStyle("-fx-background-color: #f4ed68;");
    }
}