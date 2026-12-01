package com.infirmary.view.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public class Header extends HBox {

    public Header(String title) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(10));
        getChildren().add(titleLabel);
    }

}
