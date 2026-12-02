package com.infirmary.view;

import javafx.application.Application;

/**
 * Run THIS class from VS Code. A main class that extends Application directly
 * often fails with "JavaFX runtime components are missing" outside of Maven.
 */
public class Launcher {
    public static void main(String[] args) {
        Application.launch(MediQuApp.class, args);
    }
}