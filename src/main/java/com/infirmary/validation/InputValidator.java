package com.infirmary.validation;

public class InputValidator {

    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidLength(String value, int min, int max) {
        if (value == null) {
            return false;
        }

        int length = value.trim().length();

        return length >= min && length <= max;
    }

    public static boolean containsOnlyDigits(String value) {
        return value != null && value.matches("\\d+");
    }

    public static boolean isValidContactNumber(String value) {
        return value != null && value.matches("[0-9+\\- ]{7,20}");
    }
}