package com.infirmary.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formats values the way the MediQu screens show them. */
public final class FormatUtil {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MM/dd/yy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);

    private FormatUtil() {}

    /** 12/01/26 */
    public static String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DATE);
    }

    /** 2:55 PM */
    public static String formatTime(LocalTime time) {
        return time == null ? "" : time.format(TIME);
    }

    /** 12/01/26 2:55 PM */
    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATE) + " " + dateTime.format(TIME);
    }

    /** ("P", 1) -> P-001, ("D", 12) -> D-012 */
    public static String formatId(String prefix, int number) {
        return String.format("%s-%03d", prefix, number);
    }

    /** "juan  DELA cruz" -> "Juan Dela Cruz" */
    public static String toTitleCase(String text) {
        if (text == null || text.isBlank()) return "";
        StringBuilder sb = new StringBuilder();
        for (String word : text.trim().split("\\s+")) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1).toLowerCase());
        }
        return sb.toString();
    }

    /** "c", "C." or " c " -> "C"; blank -> "" (what gets stored). */
    public static String cleanInitial(String initial) {
        if (initial == null) return "";
        String s = initial.trim().replace(".", "");
        return s.isEmpty() ? "" : s.substring(0, 1).toUpperCase();
    }

    /** Patients/Doctors tables: "Miguel C. Anselmo" */
    public static String formatFullName(String first, String middleInitial, String last) {
        String mi = cleanInitial(middleInitial);
        return mi.isEmpty() ? first + " " + last : first + " " + mi + ". " + last;
    }

    /** Appointments table and dashboard: "Miguel Anselmo" */
    public static String formatShortName(String first, String last) {
        return first + " " + last;
    }

    /** Doctors table: "Dr. Gwayne B. Nueva" */
    public static String formatDoctorFullName(String first, String middleInitial, String last) {
        return "Dr. " + formatFullName(first, middleInitial, last);
    }

    /** Appointments table and dashboard: "Dr. Gwayne Nueva" */
    public static String formatDoctorShortName(String first, String last) {
        return "Dr. " + formatShortName(first, last);
    }
}
