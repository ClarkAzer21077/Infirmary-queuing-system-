package com.infirmary.validation;

import com.infirmary.model.Appointment;
import com.infirmary.model.Appointment.Status;
import com.infirmary.validation.PatientValidator.Result;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Add/Edit Appointment form: Patient, Doctor, Date & Time of Appointment. */
public final class AppointmentValidator {

    /** Accepted typing styles: "12/01/26 2:55 PM" and "12/1/2026 2:55 pm". */
    private static final List<DateTimeFormatter> INPUT_FORMATS = List.of(
            build("M/d/uu h:mm a"),
            build("M/d/uuuu h:mm a"));

    private AppointmentValidator() {}

    private static DateTimeFormatter build(String pattern) {
        return new DateTimeFormatterBuilder()
                .parseCaseInsensitive()
                .appendPattern(pattern)
                .toFormatter(Locale.ENGLISH)
                .withResolverStyle(ResolverStyle.STRICT);
    }

    /** Parses what the user typed in the "Date & Time of Appointment" box. */
    public static Optional<LocalDateTime> parseDateTime(String text) {
        if (text == null || text.isBlank()) return Optional.empty();
        String cleaned = text.trim().replaceAll("\\s+", " ");
        for (DateTimeFormatter format : INPUT_FORMATS) {
            try {
                return Optional.of(LocalDateTime.parse(cleaned, format));
            } catch (DateTimeParseException ignored) {
                // try the next format
            }
        }
        return Optional.empty();
    }

    /** True if the given minute is already over. */
    public static boolean isPast(LocalDateTime dateTime) {
        return dateTime.isBefore(LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));
    }

    /** @param requireFuture true when the date/time is new or changed */
    public static Result validate(String patientId, String doctorId,
                                  String dateTimeText, boolean requireFuture) {
        Result r = new Result();

        if (PatientValidator.isBlank(patientId)) r.add("Please select a patient.");
        if (PatientValidator.isBlank(doctorId)) r.add("Please select a doctor.");

        if (PatientValidator.isBlank(dateTimeText)) {
            r.add("Date and time is required.");
        } else {
            Optional<LocalDateTime> parsed = parseDateTime(dateTimeText);
            if (parsed.isEmpty()) {
                r.add("Use the format MM/dd/yy h:mm AM/PM, for example 12/01/26 2:55 PM.");
            } else if (requireFuture && isPast(parsed.get())) {
                r.add("Appointment date and time cannot be in the past.");
            }
        }
        return r;
    }

    /** PENDING -> ONGOING -> DONE, never backwards. */
    public static boolean canTransition(Status from, Status to) {
        return (from == Status.PENDING && to == Status.ONGOING)
            || (from == Status.ONGOING && to == Status.DONE);
    }

    /** True if the doctor already has an unfinished appointment at that exact minute. */
    public static boolean hasConflict(List<Appointment> all, String doctorId,
                                      LocalDateTime when, String ignoreId) {
        return all.stream().anyMatch(a ->
                a.getDoctorId().equals(doctorId)
                && a.getStatus() != Status.DONE
                && !a.getId().equals(ignoreId)
                && a.getDateTime().withSecond(0).withNano(0).equals(when.withSecond(0).withNano(0)));
    }

    /** True if the doctor is currently seeing a patient. */
    public static boolean hasOngoing(List<Appointment> all, String doctorId) {
        return all.stream().anyMatch(a ->
                a.getDoctorId().equals(doctorId) && a.getStatus() == Status.ONGOING);
    }
}
