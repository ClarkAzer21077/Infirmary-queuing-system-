package com.infirmary.view.components;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.util.Duration;

/** Teal navigation bar on the left, with Log Out at the bottom. */
public class Sidebar extends VBox {

    public enum Page {
        DASHBOARD("Dashboard", Icons.DASHBOARD),
        PATIENTS("Patients", Icons.PATIENTS),
        DOCTORS("Doctors", Icons.DOCTOR),
        APPOINTMENTS("Appointments", Icons.APPOINTMENTS);

        private final String label;
        private final String icon;

        Page(String label, String icon) {
            this.label = label;
            this.icon = icon;
        }

        public String getLabel() {
            return label;
        }

        public String getIcon() {
            return icon;
        }
    }

    private final Map<Page, Button> items = new EnumMap<>(Page.class);

    public Sidebar(Consumer<Page> onNavigate, Runnable onLogout) {
        getStyleClass().add("sidebar");
        setPrefWidth(180);
        setMinWidth(180);

        VBox nav = new VBox(6);
        nav.setPadding(new Insets(0, 0, 0, 14));

        for (Page page : Page.values()) {
            Button item = new Button(
                    page.getLabel(),
                    Icons.of(page.getIcon(), 20, Theme.NAVY));

            item.getStyleClass().add("nav-item");
            item.setMaxWidth(Double.MAX_VALUE);
            item.setOnAction(e -> onNavigate.accept(page));
            addHoverAnimation(item, 4, 1.025);

            items.put(page, item);
            nav.getChildren().add(item);
        }

        Region above = new Region();
        Region below = new Region();

        VBox.setVgrow(above, Priority.ALWAYS);
        VBox.setVgrow(below, Priority.ALWAYS);

        Button logout = new Button(
                "Log Out",
                Icons.of(Icons.LOGOUT, 22, Theme.NAVY));

        logout.getStyleClass().add("logout-bar");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(e -> onLogout.run());
        addHoverAnimation(logout, 0, 1.018);

        getChildren().addAll(above, nav, below, logout);
    }

    private void addHoverAnimation(Button button, double translateX, double hoverScale) {
        ParallelTransition enter = hoverTransition(button, translateX, hoverScale);
        ParallelTransition exit = hoverTransition(button, 0, 1.0);

        button.hoverProperty().addListener((observable, oldValue, hovering) ->
                (hovering ? enter : exit).playFromStart());
    }

    private ParallelTransition hoverTransition(Button button, double translateX, double scale) {
        TranslateTransition move = new TranslateTransition(Duration.millis(180), button);
        move.setToX(translateX);
        move.setInterpolator(Interpolator.EASE_BOTH);

        ScaleTransition resize = new ScaleTransition(Duration.millis(180), button);
        resize.setToX(scale);
        resize.setToY(scale);
        resize.setInterpolator(Interpolator.EASE_BOTH);

        return new ParallelTransition(move, resize);
    }

    /** Highlights the current page. */
    public void setActive(Page page) {
        for (Map.Entry<Page, Button> entry : items.entrySet()) {
            entry.getValue().getStyleClass().remove("nav-item-active");

            if (entry.getKey() == page) {
                entry.getValue().getStyleClass().add("nav-item-active");
            }
        }
    }
}