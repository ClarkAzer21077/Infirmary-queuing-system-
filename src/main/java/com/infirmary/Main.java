package com.infirmary;

import javafx.application.Application;
import javafx.stage.Stage;
import com.infirmary.config.AppConfig;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {

        primaryStage.setTitle(AppConfig.WINDOW_TITLE);
        primaryStage.show();

    }

    public static void main(String[] args) {
        launch(args);
    }

}
