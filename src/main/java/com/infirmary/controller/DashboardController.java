package com.infirmary.controller;

import com.infirmary.view.screens.DashboardScreen;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class DashboardController {

    private final Stage primaryStage;

    public DashboardController(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void showDashboard() {

        DashboardScreen dashboardScreen = new DashboardScreen();

        Scene scene = new Scene(dashboardScreen, 1100, 700);

        primaryStage.setScene(scene);
        primaryStage.show();
    }
}