package com.infirmary.controller;

import com.infirmary.model.User;
import com.infirmary.service.AuthenticationService;
import com.infirmary.validation.LoginValidator;
import com.infirmary.view.screens.LoginScreen;

import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.Optional;

public class LoginController {

    private final LoginScreen loginScreen;
    private final Stage primaryStage;
    private final AuthenticationService authenticationService;

    public LoginController(LoginScreen loginScreen, Stage primaryStage) {
        this.loginScreen = loginScreen;
        this.primaryStage = primaryStage;
        this.authenticationService = new AuthenticationService();

        loginScreen.getLoginButton().setOnAction(event -> handleLogin());
    }

    private void handleLogin() {
        String username = loginScreen.getUsername().trim();
        String password = loginScreen.getPassword();

        if (!LoginValidator.isValidLoginInput(username, password)) {
            showAlert("Invalid Input", 
                    LoginValidator.getErrorMessage(username, password));
            return;
        }

        try {
            Optional<User> authenticatedUser =
                    authenticationService.authenticate(username, password);

            if (authenticatedUser.isPresent()) {
                new DashboardController(primaryStage).showDashboard();
            } else {
                showAlert("Login Failed",
                        "Incorrect username or password.");
            }

        } catch (SQLException e) {
            showAlert("Database Error",
                    "Unable to connect to the database. Please try again.");
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
