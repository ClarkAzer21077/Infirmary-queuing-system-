package com.infirmary.view.screens;

import com.infirmary.view.components.Dialogs;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.Duration;

/**
 * Common frame for every page inside the main window: big title on the left,
 * a toolbar on the right, the page content, and a notice line at the bottom.
 * Each page implements refresh() to reload its data from the backend.
 */
public abstract class BaseScreen extends VBox {
    private final HBox toolbar = new HBox(10);
    private final Label notice = new Label();
    private final PauseTransition clearNotice = new PauseTransition(Duration.seconds(4));

    protected BaseScreen(String title) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("page-title");
        titleLabel.setMinWidth(Region.USE_PREF_SIZE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        toolbar.setAlignment(Pos.CENTER_RIGHT);
        HBox top = new HBox(10, titleLabel, spacer, toolbar);
        top.setAlignment(Pos.CENTER_LEFT);

        notice.getStyleClass().add("notice");
        clearNotice.setOnFinished(e -> notice.setText(""));

        setSpacing(12);
        setPadding(new Insets(18, 28, 14, 28));
        getChildren().addAll(top, notice);
    }

    /** Reloads the data shown on this page. */
    public abstract void refresh();

    /** Controls placed here appear on the right of the title (search box, Add button...). */
    protected HBox getToolbar() {
        return toolbar;
    }

    /** Stops a toolbar control from being squeezed into "Sear..." when the window is narrow. */
    protected static <N extends Region> N keepSize(N control) {
        control.setMinWidth(Region.USE_PREF_SIZE);
        return control;
    }

    /** Sets the main content. Call once, from the subclass constructor. */
    protected void setContent(Node content) {
        VBox.setVgrow(content, Priority.ALWAYS);
        getChildren().add(1, content);
    }

    /** Shows a short green confirmation at the bottom that disappears by itself. */
    protected void showNotice(String message) {
        notice.setText(message);
        clearNotice.playFromStart();
    }

    protected void showError(String message) {
        Dialogs.error(owner(), message);
    }

    protected boolean confirm(String message) {
        return Dialogs.confirm(owner(), message);
    }

    /** The window this page is in, or null if it is not on screen yet. */
    protected Window owner() {
        return getScene() == null ? null : getScene().getWindow();
    }
}
