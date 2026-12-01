package com.infirmary.validation;

public class LoginValidator {

    public static boolean isValidLoginInput(
            String username,
            String password) {

        return InputValidator.isNotEmpty(username)
                && InputValidator.isNotEmpty(password);
    }

    public static String getErrorMessage(
            String username,
            String password) {

        if (!InputValidator.isNotEmpty(username)) {
            return "Username is required.";
        }

        if (!InputValidator.isNotEmpty(password)) {
            return "Password is required.";
        }

        return "";
    }
}