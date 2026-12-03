package com.infirmary.view;

import com.infirmary.view.components.Dialogs;
import com.infirmary.view.components.Theme;
import com.infirmary.view.gateway.ClinicGateway;
import com.infirmary.view.gateway.InMemoryClinicGateway;
import com.infirmary.view.gateway.JdbcClinicGateway;
import com.infirmary.view.screens.LoginScreen;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Starts the UI: login window first, then the main window. */
public class MediQuApp extends Application {
    private Stage stage;
    private ClinicGateway gateway;
    private StackPane root;
    private boolean loading;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        gateway = createGateway();
        stage.setTitle("MediQu");
        showLogin();
        stage.show();
    }

    /** Creates the configured persistence gateway. */
    protected ClinicGateway createGateway() {
        String storage = System.getenv("MEDIQU_STORAGE");
        if (storage == null || storage.isBlank()
                || "postgres".equalsIgnoreCase(storage)) {
            return new JdbcClinicGateway();
        }
        if ("local".equalsIgnoreCase(storage)) {
            return new InMemoryClinicGateway();
        }
        throw new IllegalStateException(
                "MEDIQU_STORAGE must be either 'postgres' or 'local'.");
    }

        private void showLogin() {
        root = new StackPane(new LoginScreen(gateway,
                userName -> transition(() -> showMain(userName))));
        stage.setOnCloseRequest(null);
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        display(962, 555);
    }

    private void showMain(String userName) {
        root = new StackPane(new AppShell(gateway, userName,
                () -> transition(this::showLogin)));
        display(1100, 680);
        stage.setMinWidth(1000);
        stage.setMinHeight(560);
        stage.setOnCloseRequest(e -> {
            if (!Dialogs.confirm(stage, "Exit MediQu?")) {
                e.consume();
            }
        });
    }

    /** Shows the current root without changing a maximized window. */
    private void display(double width, double height) {
        Scene scene = stage.getScene();
        if (scene == null) {
            scene = new Scene(root, width, height);
            scene.getStylesheets().add(Theme.stylesheet());
            stage.setScene(scene);
        } else {
            scene.setRoot(root);
            if (!stage.isMaximized()) {
                stage.setWidth(width + stage.getWidth() - scene.getWidth());
                stage.setHeight(height + stage.getHeight() - scene.getHeight());
                stage.centerOnScreen();
            }
        }
        stage.setResizable(true);
        fadeIn(root);
    }

        /** Short loading bar on top, then switch straight to the next screen. */
    private void transition(Runnable next) {
        if (loading) {
            return;
        }
        loading = true;
        root.setMouseTransparent(true);

        ProgressBar bar = new ProgressBar(0);
        bar.getStyleClass().add("loading-bar");
        bar.setMaxWidth(Double.MAX_VALUE);
        StackPane.setAlignment(bar, Pos.TOP_CENTER);
        root.getChildren().add(bar);

        Timeline fill = new Timeline(new KeyFrame(Duration.millis(700),
                new KeyValue(bar.progressProperty(), 1, Interpolator.EASE_BOTH)));
        fill.setOnFinished(e -> {
            loading = false;
            next.run();
        });
        fill.play();
    }

    /** New screen rises slightly into place. */
    private void fadeIn(StackPane pane) {
        Interpolator smooth = Interpolator.SPLINE(0.2, 0.8, 0.2, 1);

        FadeTransition fade = new FadeTransition(Duration.millis(220), pane);
        fade.setFromValue(0.6);
        fade.setToValue(1);
        fade.setInterpolator(smooth);

        javafx.animation.TranslateTransition slide =
                new javafx.animation.TranslateTransition(Duration.millis(280), pane);
        slide.setFromY(14);
        slide.setToY(0);
        slide.setInterpolator(smooth);

        new javafx.animation.ParallelTransition(fade, slide).play();
    }}