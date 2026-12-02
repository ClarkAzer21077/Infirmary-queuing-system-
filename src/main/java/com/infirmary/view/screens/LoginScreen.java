package com.infirmary.view.screens;

import java.io.InputStream;
import java.util.function.Consumer;

import com.infirmary.view.components.CustomButton;
import com.infirmary.view.components.Icons;
import com.infirmary.view.components.Theme;
import com.infirmary.view.gateway.ClinicException;
import com.infirmary.view.gateway.ClinicGateway;

import javafx.beans.binding.Bindings;
import javafx.beans.binding.NumberBinding;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;

/**
 * The sign-in page. It is laid out on a fixed 740 x 427 canvas (the size of the
 * mockup) that scales to fit the window, so it always looks like the design.
 */
public class LoginScreen extends StackPane {
    private static final double W = 740;
    private static final double H = 427;

    private final ClinicGateway gateway;
    private final Consumer<String> onSuccess;
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label errorLabel = new Label();

    /** onSuccess receives the display name of the logged-in user. */
    public LoginScreen(ClinicGateway gateway, Consumer<String> onSuccess) {
        this.gateway = gateway;
        this.onSuccess = onSuccess;
        getStyleClass().add("login-root");

        Pane canvas = new Pane();
        canvas.getStyleClass().add("login-canvas");
        canvas.setMinSize(W, H);
        canvas.setPrefSize(W, H);
        canvas.setMaxSize(W, H);
        canvas.setClip(new Rectangle(W, H));

        // Background art: a teal cloud with a slightly offset yellow cloud on top.
        canvas.getChildren().add(cloud(-40, -8, Color.web("#48BFC9")));
        canvas.getChildren().add(cloud(0, 0, Color.web("#FFDD57")));

        // Left side: logo, name, tagline.
        Node logo = loadLogo();
        logo.relocate(63, 50);
        Label wordmark = new Label("MediQu");
        wordmark.getStyleClass().add("login-wordmark");
        wordmark.relocate(54, 222);
        Label tagline = new Label("A clinic appointment queuing system");
        tagline.getStyleClass().add("login-tagline");
        tagline.relocate(58, 286);

        // Right side: the form.
        Label heading = new Label("Sign in to continue.");
        heading.getStyleClass().add("login-heading");
        heading.setPrefWidth(244);
        heading.relocate(458, 125);

        HBox userRow = field(Icons.USER, usernameField, "Username");
        userRow.relocate(458, 165);
        HBox passRow = field(Icons.LOCK, passwordField, "Password");
        passRow.relocate(458, 212);

        CustomButton loginButton = new CustomButton("LOG IN", Icons.LOGIN, CustomButton.Kind.LOGIN);
        loginButton.setPrefSize(244, 43);
        loginButton.setDefaultButton(true);
        loginButton.setOnAction(e -> attemptLogin());
        loginButton.relocate(458, 257);

        errorLabel.getStyleClass().add("login-error");
        errorLabel.setPrefWidth(244);
        errorLabel.relocate(458, 308);

        canvas.getChildren().addAll(logo, wordmark, tagline, heading, userRow, passRow, loginButton, errorLabel);

        Group scaled = new Group(canvas);
        NumberBinding fit = Bindings.min(widthProperty().divide(W), heightProperty().divide(H));
        scaled.scaleXProperty().bind(fit);
        scaled.scaleYProperty().bind(fit);
        getChildren().add(scaled);
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Enter your username and password.");
            return;
        }
        try {
            String displayName = gateway.login(username, password);
            errorLabel.setText("");
            passwordField.clear();
            onSuccess.accept(displayName);
        } catch (ClinicException e) {
            errorLabel.setText(e.getMessage());
            passwordField.clear();
            passwordField.requestFocus();
        }
    }

    /** One input row: a round icon box on the left and the text field overlapping it. */
    private static HBox field(String iconPath, TextInputControl input, String prompt) {
        StackPane iconBox = new StackPane(Icons.of(iconPath, 18, Color.web("#555E66")));
        iconBox.getStyleClass().add("login-icon-box");
        iconBox.setMinSize(40, 32);
        iconBox.setPrefSize(40, 32);
        iconBox.setMaxSize(40, 32);

        input.setPromptText(prompt);
        input.getStyleClass().add("login-input");
        input.setPrefSize(210, 32);

        HBox row = new HBox(-6, iconBox, input);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /** Two overlapping circles plus a block, merged into one cloud outline. */
    private static Shape cloud(double dx, double dy, Color color) {
        Shape upper = new Circle(582 + dx, 165 + dy, 168);
        Shape lower = new Circle(425 + dx, 335 + dy, 150);
        Shape body = new Rectangle(425 + dx, 165, 400, 400);
        Shape cloud = Shape.union(Shape.union(upper, lower), body);
        cloud.setFill(color);
        cloud.setStroke(null);
        return cloud;
    }

    private static Node loadLogo() {
        InputStream stream = LoginScreen.class.getResourceAsStream("/com/infirmary/view/logo.png");
        if (stream == null) {
            return Icons.of(Icons.HEART, 120, Theme.TEAL);
        }
        ImageView view = new ImageView(new Image(stream));
        view.setFitWidth(180);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        return view;
    }
}
