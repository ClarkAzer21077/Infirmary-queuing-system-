package com.infirmary.view.gateway;

/** Thrown by the backend when an operation is not allowed. The message is shown to the user as-is. */
public class ClinicException extends Exception {
    public ClinicException(String message) {
        super(message);
    }

    public ClinicException(String message, Throwable cause) {
        super(message, cause);
    }
}
