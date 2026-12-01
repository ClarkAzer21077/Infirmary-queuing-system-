package com.infirmary.view.screens;

import com.infirmary.view.components.CustomButton;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class LoginScreen extends VBox {

    private final TextField usernameField;
    private final PasswordField passwordField;
    private final CustomButton loginButton;

    public LoginScreen() {

        Label titleLabel = new Label("Infirmary Queuing System");
        Label subtitleLabel = new Label("Staff Login");

        usernameField = new TextField();
        usernameField.setPromptText("Username");

        passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        loginButton = new CustomButton("Login");
        loginButton.setMaxWidth(Double.MAX_VALUE);

        titleLabel.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #1E293B;"
        );

        subtitleLabel.setStyle(
            "-fx-font-size: 14px;" +
            "-fx-text-fill: #64748B;"
        );

        setAlignment(Pos.CENTER);
        setSpacing(15);
        setPadding(new Insets(40));
        setMaxWidth(400);

        setStyle("-fx-background-color: white;");

        getChildren().addAll(
            titleLabel,
            subtitleLabel,
            usernameField,
            passwordField,
            loginButton
        );
    }

    public String getUsername() {
        return usernameField.getText();
    }

    public String getPassword() {
        return passwordField.getText();
    }

    public CustomButton getLoginButton() {
        return loginButton;
    }
}