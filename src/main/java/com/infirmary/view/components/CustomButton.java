package com.infirmary.view.components;

import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.paint.Color;

/** One button class for the whole app. The Kind decides the look. */
public class CustomButton extends Button {

    public enum Kind { PRIMARY, EDIT, DELETE, LOGIN }

    public CustomButton(String text, String iconPath, Kind kind) {
        super(text);

        double iconSize = 16;
        Color iconColor = Theme.NAVY;

        switch (kind) {
            case EDIT:
                getStyleClass().add("btn-edit");
                iconColor = Color.BLACK;
                setTooltip(new Tooltip("Edit"));
                break;

            case DELETE:
                getStyleClass().add("btn-delete");
                iconColor = Color.BLACK;
                setTooltip(new Tooltip("Delete"));
                break;

            case LOGIN:
                getStyleClass().add("btn-login");
                iconColor = Color.web("#F2FDFF");
                iconSize = 28;
                break;

            default:
                getStyleClass().add("btn-primary");
                break;
        }

        if (iconPath != null) {
            setGraphic(Icons.of(iconPath, iconSize, iconColor));
        }
    }
}