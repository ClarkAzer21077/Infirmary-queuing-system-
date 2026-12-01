package com.infirmary.view.components;

import javafx.scene.control.Button;

public class CustomButton extends Button {

    public CustomButton(String text) {
        super(text);
        
        setStyle("-fx-background-color: #4CAF50;" + " -fx-text-fill: white; " + " -fx-font-size: 14px; " + " -fx-font-weight: bold; " + " -fx-background-radius: 5px" + " -fx-padding: 10px 20px;" + " -fx-cursor: hand;");
    }

}
