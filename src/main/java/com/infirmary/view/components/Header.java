package com.infirmary.view.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

/** Yellow top bar: logo, app name, and "Welcome, user!". */
public class Header extends HBox {
    private final Label welcome = new Label();

    public Header(String userName) {
        getStyleClass().add("header");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(8);

        StackPane logo = new StackPane(
                Icons.of(Icons.HEART, 36, Theme.TEAL),
                Icons.of(Icons.PLUS, 16, Color.WHITE));
        Label brand = new Label("MediQu");
        brand.getStyleClass().add("header-brand");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        welcome.getStyleClass().add("header-welcome");
        setUserName(userName);

        getChildren().addAll(logo, brand, spacer, welcome, Icons.of(Icons.USER, 30, Color.web("#5A6470")));
    }

    public final void setUserName(String userName) {
        welcome.setText("Welcome, " + userName + "!");
    }
}
