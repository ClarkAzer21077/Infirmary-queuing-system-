package com.infirmary.validation;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Add/Edit Patient form: First Name, Middle initial, Last Name, Gender, Address (+ Age).
 * Also holds the small Result type that the other validators and controllers return.
 */
public final class PatientValidator {

    /** Outcome of a validation or controller action. Empty error list = success. */
    public static class Result {
        private final List<String> errors = new ArrayList<>();

        public static Result ok() { return new Result(); }

        public static Result error(String message) {
            Result r = new Result();
            r.add(message);
            return r;
        }

        public static Result fromException(Exception e) {
            String detail = e.getMessage();
            return error("Something went wrong" + (detail == null || detail.isBlank() ? "." : ": " + detail));
        }

        public void add(String error) { errors.add(error); }
        public void merge(Result other) { errors.addAll(other.errors); }
        public boolean isValid() { return errors.isEmpty(); }
        public List<String> getErrors() { return errors; }
        public String message() { return String.join("\n", errors); }
    }

    private static final Pattern NAME = Pattern.compile("^\\p{L}[\\p{L} .'-]{1,39}$");
    private static final Pattern INITIAL = Pattern.compile("^\\p{L}\\.?$");

    private PatientValidator() {}

    public static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    /** Returns the age, or null if the text is not a whole number from 1 to 120. */
    public static Integer parseAge(String text) {
        if (isBlank(text)) return null;
        try {
            int age = Integer.parseInt(text.trim());
            return (age >= 1 && age <= 120) ? age : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Result validate(String first, String middleInitial, String last,
                                  String gender, String address, String ageText) {
        Result r = new Result();

        if (isBlank(first)) r.add("First name is required.");
        else if (!NAME.matcher(first.trim()).matches())
            r.add("First name must be 2-40 letters (spaces, . ' - allowed).");

        if (!isBlank(middleInitial) && !INITIAL.matcher(middleInitial.trim()).matches())
            r.add("Middle initial must be a single letter.");

        if (isBlank(last)) r.add("Last name is required.");
        else if (!NAME.matcher(last.trim()).matches())
            r.add("Last name must be 2-40 letters (spaces, . ' - allowed).");

        if (isBlank(gender)) r.add("Please select a gender.");
        else if (!gender.trim().equalsIgnoreCase("Male") && !gender.trim().equalsIgnoreCase("Female"))
            r.add("Gender must be Male or Female.");

        if (isBlank(address)) r.add("Address is required.");
        else if (address.trim().length() < 5 || address.trim().length() > 100)
            r.add("Address must be 5-100 characters.");

        if (parseAge(ageText) == null) r.add("Age must be a whole number from 1 to 120.");

        return r;
    }
}
