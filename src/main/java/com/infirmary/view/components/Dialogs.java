package com.infirmary.view.components;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

/** Small helpers so every message box looks the same. The owner may be null. */
public final class Dialogs {

    private Dialogs() {
    }

    public static void info(Window owner, String message) {
        create(Alert.AlertType.INFORMATION, owner, message, ButtonType.OK).showAndWait();
    }

    public static void error(Window owner, String message) {
        create(Alert.AlertType.ERROR, owner, message, ButtonType.OK).showAndWait();
    }

    /** Asks a yes/no question. "No" is the default button so Enter never confirms by accident. */
    public static boolean confirm(Window owner, String message) {
        Alert alert = create(Alert.AlertType.CONFIRMATION, owner, message, ButtonType.YES, ButtonType.NO);
        ((Button) alert.getDialogPane().lookupButton(ButtonType.YES)).setDefaultButton(false);
        ((Button) alert.getDialogPane().lookupButton(ButtonType.NO)).setDefaultButton(true);
        return alert.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    private static Alert create(Alert.AlertType type, Window owner, String message, ButtonType... buttons) {
        Alert alert = new Alert(type, message, buttons);
        alert.setTitle("MediQu");
        alert.setHeaderText(null);
        if (owner != null) {
            alert.initOwner(owner);
        }
        alert.getDialogPane().getStylesheets().add(Theme.stylesheet());
        return alert;
    }
}
