package com.infirmary.view.components;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;

/** Yellow top bar: logo, app name, and welcome message. */
public class Header extends HBox {

    private final Label welcome = new Label();

    public Header(String userName) {
        getStyleClass().add("header");
        setViewOrder(-2);
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(8);

        ImageView logo = new ImageView(new Image(
                Header.class.getResourceAsStream("/com/infirmary/view/logo.png"),
                200, 200, true, true));

        logo.setFitWidth(52);
        logo.setFitHeight(52);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);

        Label brand = new Label("MediQu");
        brand.getStyleClass().add("header-brand");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        welcome.getStyleClass().add("header-welcome");
        setUserName(userName);

        getChildren().addAll(
                logo,
                brand,
                spacer,
                welcome,
                Icons.of(Icons.USER, 30, Color.web("#5A6470")));
    }

    public final void setUserName(String userName) {
        welcome.setText("Welcome, " + userName + "!");
    }
}