package com.infirmary.view;

import com.infirmary.view.components.Dialogs;
import com.infirmary.view.components.Theme;
import com.infirmary.view.gateway.ClinicGateway;
import com.infirmary.view.gateway.InMemoryClinicGateway;
import com.infirmary.view.screens.LoginScreen;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Starts the UI: login window first, then the main window. */
public class MediQuApp extends Application {
    private Stage stage;
    private ClinicGateway gateway;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        gateway = createGateway();
        stage.setTitle("MediQu");
        showLogin();
        stage.show();
    }

    /**
     * INTEGRATION POINT: return the gateway that talks to the real services here.
     * The in-memory one is only for running the UI on its own.
     */
    protected ClinicGateway createGateway() {
        return new InMemoryClinicGateway();
    }

    private void showLogin() {
        Scene scene = new Scene(new LoginScreen(gateway, this::showMain), 962, 555);
        scene.getStylesheets().add(Theme.stylesheet());
        stage.setOnCloseRequest(null);
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        stage.setResizable(false);
        stage.setScene(scene);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    private void showMain(String userName) {
        Scene scene = new Scene(new AppShell(gateway, userName, this::showLogin), 1100, 680);
        scene.getStylesheets().add(Theme.stylesheet());
        stage.setResizable(true);
        stage.setScene(scene);
        stage.sizeToScene();
        stage.setMinWidth(1000);
        stage.setMinHeight(560);
        stage.centerOnScreen();
        stage.setOnCloseRequest(e -> {
            if (!Dialogs.confirm(stage, "Exit MediQu?")) {
                e.consume();
            }
        });
    }
}
