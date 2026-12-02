package com.infirmary.view.screens;

import java.io.InputStream;
import java.util.function.Consumer;

import com.infirmary.view.components.CustomButton;
import com.infirmary.view.components.Icons;
import com.infirmary.view.components.Theme;
import com.infirmary.view.gateway.ClinicException;
import com.infirmary.view.gateway.ClinicGateway;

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
import javafx.scene.transform.Scale;

/** The sign-in page. It fills any window size while keeping the design's proportions. */
public class LoginScreen extends StackPane {
    private static final double W = 740;
    private static final double H = 427;

    private final ClinicGateway gateway;
    private final Consumer<String> onSuccess;
    private final TextField usernameField = new TextField();
    private final PasswordField passwordField = new PasswordField();
    private final Label errorLabel = new Label();

    private final Pane canvas = new Pane();
    private final Group art;
    private final Group brand;
    private final Group form;

    /** onSuccess receives the display name of the logged-in user. */
    public LoginScreen(ClinicGateway gateway, Consumer<String> onSuccess) {
        this.gateway = gateway;
        this.onSuccess = onSuccess;
        getStyleClass().add("login-root");
        canvas.getStyleClass().add("login-canvas");

        // Background art
        art = new Group(
                cloud(-40, -8, Color.web("#48BFC9")),
                cloud(0, 0, Color.web("#FFDD57")));

        // Left side
        Node logo = loadLogo();
        logo.relocate(43, 44);

        Label wordmark = new Label("MediQu");
        wordmark.getStyleClass().add("login-wordmark");
        wordmark.relocate(58, 222);

        Label tagline = new Label("A clinic appointment queuing system");
        tagline.getStyleClass().add("login-tagline");
        tagline.relocate(58, 286);

        brand = new Group(logo, wordmark, tagline);

        // Right side
        Label heading = new Label("Sign in to continue.");
        heading.getStyleClass().add("login-heading");
        heading.setPrefWidth(244);
        heading.relocate(458, 125);

        HBox userRow = field(Icons.USER, usernameField, "Username");
        userRow.relocate(458, 165);

        HBox passRow = field(Icons.LOCK, passwordField, "Password");
        passRow.relocate(458, 212);

        CustomButton loginButton =
                new CustomButton("LOG IN", Icons.LOGIN, CustomButton.Kind.LOGIN);
        loginButton.setPrefSize(244, 43);
        loginButton.setDefaultButton(true);
        loginButton.setOnAction(e -> attemptLogin());
        loginButton.relocate(458, 257);

        errorLabel.getStyleClass().add("login-error");
        errorLabel.setPrefWidth(244);
        errorLabel.relocate(458, 308);

        form = new Group(heading, userRow, passRow, loginButton, errorLabel);

        canvas.getChildren().addAll(art, brand, form);
        canvas.setManaged(false);
        getChildren().add(canvas);

        setMinSize(0, 0);
        setPrefSize(962, 555);

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);
    }

    @Override
    protected void layoutChildren() {
        double scale = Math.min(getWidth() / W, getHeight() / H);

        if (scale <= 0) {
            return;
        }

        double width = getWidth() / scale;
        double height = getHeight() / scale;
        double extraX = width - W;
        double extraY = height - H;

        canvas.getTransforms().setAll(new Scale(scale, scale, 0, 0));
        canvas.resizeRelocate(0, 0, width, height);

        art.setTranslateX(extraX);
        art.setTranslateY(extraY / 2);
        brand.setTranslateX(extraX / 2);
        brand.setTranslateY(extraY / 2);
        form.setTranslateX(extraX);
        form.setTranslateY(extraY / 2);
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
            onSuccess.accept(displayName);
        } catch (ClinicException e) {
            errorLabel.setText(e.getMessage());
            passwordField.clear();
            passwordField.requestFocus();
        }
    }

    /** One input row: a round icon box on the left and the text field overlapping it. */
    private static HBox field(String iconPath, TextInputControl input, String prompt) {
        StackPane iconBox =
                new StackPane(Icons.of(iconPath, 18, Color.web("#555E66")));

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

    /** Cloud outline whose body extends far enough to reach the window edges. */
    private static Shape cloud(double dx, double dy, Color color) {
        Shape upper = new Circle(582 + dx, 165 + dy, 168);
        Shape lower = new Circle(425 + dx, 335 + dy, 150);
        Shape body = new Rectangle(425 + dx, 165, 3000, 3000);

        Shape cloud = Shape.union(Shape.union(upper, lower), body);
        cloud.setFill(color);
        cloud.setStroke(null);

        return cloud;
    }

    private static Node loadLogo() {
        InputStream stream = LoginScreen.class.getResourceAsStream(
                "/com/infirmary/view/logo.png");

        if (stream == null) {
            return Icons.of(Icons.HEART, 120, Theme.TEAL);
        }

        ImageView view = new ImageView(new Image(stream));
        view.setFitWidth(210);
        view.setPreserveRatio(true);
        view.setSmooth(true);

        return view;
    }
}