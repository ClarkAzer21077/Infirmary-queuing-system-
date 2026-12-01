package com.infirmary;

import com.infirmary.config.AppConfig;
import com.infirmary.controller.LoginController;
import com.infirmary.view.screens.LoginScreen;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {

        primaryStage.setTitle(AppConfig.WINDOW_TITLE);

        LoginScreen loginScreen = new LoginScreen();

        // Connect the login screen to its controller
        new LoginController(loginScreen, primaryStage);

        // Center the login screen inside the window
        StackPane root = new StackPane(loginScreen);

        root.setStyle("-fx-background-color: #F1F5F9;");

        Scene scene = new Scene(root, 900, 600);

        primaryStage.setScene(scene);
        primaryStage.setMinWidth(700);
        primaryStage.setMinHeight(500);

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}