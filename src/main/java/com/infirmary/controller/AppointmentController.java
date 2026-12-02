package com.infirmary.controller;

import com.infirmary.model.Appointment;
import com.infirmary.model.Appointment.Status;
import com.infirmary.model.Doctor;
import com.infirmary.model.Patient;
import com.infirmary.service.AppointmentService;
import com.infirmary.service.DoctorService;
import com.infirmary.service.PatientService;
import com.infirmary.util.FormatUtil;
import com.infirmary.validation.AppointmentValidator;
import com.infirmary.validation.PatientValidator.Result;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Appointments screen: table rows, New Appointment form, edit (pencil), delete (trash), status. */
public class AppointmentController {

    /** Item for the Patient / Doctor drop-downs; shows the label, keeps the id. */
    public static class Option {
        private final String id, label;

        Option(String id, String label) {
            this.id = id;
            this.label = label;
        }

        public String getId() { return id; }
        public String getLabel() { return label; }
        @Override public String toString() { return label; }
    }

    /** One table row: Date/Time | Patient | Doctor | Status. */
    public static class Row {
        private final String id, patientId, doctorId, dateText, timeText, patientName, doctorName;
        private final LocalDateTime dateTime;
        private final Status status;

        Row(Appointment a, String patientName, String doctorName) {
            this.id = a.getId();
            this.patientId = a.getPatientId();
            this.doctorId = a.getDoctorId();
            this.dateTime = a.getDateTime();
            this.dateText = FormatUtil.formatDate(a.getDateTime().toLocalDate());
            this.timeText = FormatUtil.formatTime(a.getDateTime().toLocalTime());
            this.patientName = patientName;
            this.doctorName = doctorName;
            this.status = a.getStatus();
        }

        public String getId() { return id; }
        public String getPatientId() { return patientId; }
        public String getDoctorId() { return doctorId; }
        public LocalDateTime getDateTime() { return dateTime; }
        public String getDateText() { return dateText; }
        public String getTimeText() { return timeText; }
        /** "12/01/26 2:55 PM" for places that use one line. */
        public String getDateTimeText() { return dateText + " " + timeText; }
        public String getPatientName() { return patientName; }
        public String getDoctorName() { return doctorName; }
        /** PENDING, ONGOING or DONE (what the table shows). */
        public String getStatus() { return status.name(); }
        public Status getStatusValue() { return status; }
    }

    private final PatientService patients;
    private final DoctorService doctors;
    private final AppointmentService appointments;

    public AppointmentController(PatientService patients, DoctorService doctors,
                                 AppointmentService appointments) {
        this.patients = patients;
        this.doctors = doctors;
        this.appointments = appointments;
    }

    public List<Option> getPatientOptions() {
        return patients.getAll().stream()
                .map(p -> new Option(p.getId(),
                        FormatUtil.formatFullName(p.getFirstName(), p.getMiddleInitial(), p.getLastName())))
                .toList();
    }

    public List<Option> getDoctorOptions() {
        return doctors.getAll().stream()
                .map(d -> new Option(d.getId(),
                        FormatUtil.formatDoctorFullName(d.getFirstName(), d.getMiddleInitial(), d.getLastName())))
                .toList();
    }

    /** Oldest first, like the sample table. */
    public List<Row> getRows() {
        return appointments.getAll().stream()
                .sorted(Comparator.comparing(Appointment::getDateTime))
                .map(a -> new Row(a, patientName(a.getPatientId()), doctorName(a.getDoctorId())))
                .toList();
    }

    public Result add(String patientId, String doctorId, String dateTimeText) {
        Result check = AppointmentValidator.validate(patientId, doctorId, dateTimeText, true);
        if (!check.isValid()) return check;

        try {
            LocalDateTime when = AppointmentValidator.parseDateTime(dateTimeText).orElseThrow();
            Result problem = checkReferencesAndSlot(patientId, doctorId, when, null);
            if (!problem.isValid()) return problem;

            appointments.add(new Appointment(null, patientId, doctorId, when, Status.PENDING));
            return Result.ok();
        } catch (Exception e) {
            return Result.fromException(e);
        }
    }

    /** Only PENDING appointments can be edited. */
    public Result update(String id, String patientId, String doctorId, String dateTimeText) {
        try {
            Optional<Appointment> existing = appointments.findById(id);
            if (existing.isEmpty()) return Result.error("That appointment no longer exists.");
            Appointment old = existing.get();
            if (old.getStatus() != Status.PENDING) {
                return Result.error("Only pending appointments can be edited.");
            }

            boolean timeChanged = AppointmentValidator.parseDateTime(dateTimeText)
                    .map(d -> !d.equals(old.getDateTime())).orElse(true);
            Result check = AppointmentValidator.validate(patientId, doctorId, dateTimeText, timeChanged);
            if (!check.isValid()) return check;

            LocalDateTime when = AppointmentValidator.parseDateTime(dateTimeText).orElseThrow();
            Result problem = checkReferencesAndSlot(patientId, doctorId, when, id);
            if (!problem.isValid()) return problem;

            appointments.update(new Appointment(id, patientId, doctorId, when, old.getStatus()));
            return Result.ok();
        } catch (Exception e) {
            return Result.fromException(e);
        }
    }

    /** PENDING -> ONGOING -> DONE. A doctor can only have one ONGOING patient at a time. */
    public Result changeStatus(String id, Status newStatus) {
        try {
            Optional<Appointment> existing = appointments.findById(id);
            if (existing.isEmpty()) return Result.error("That appointment no longer exists.");
            Appointment a = existing.get();

            if (!AppointmentValidator.canTransition(a.getStatus(), newStatus)) {
                return Result.error("An appointment cannot go from " + a.getStatus() + " to " + newStatus + ".");
            }
            if (newStatus == Status.ONGOING
                    && AppointmentValidator.hasOngoing(appointments.getAll(), a.getDoctorId())) {
                return Result.error(doctorName(a.getDoctorId()) + " is already seeing a patient.");
            }
            appointments.update(new Appointment(a.getId(), a.getPatientId(), a.getDoctorId(),
                    a.getDateTime(), newStatus));
            return Result.ok();
        } catch (Exception e) {
            return Result.fromException(e);
        }
    }

    public Result delete(String id) {
        try {
            if (appointments.findById(id).isEmpty()) return Result.error("That appointment no longer exists.");
            appointments.delete(id);
            return Result.ok();
        } catch (Exception e) {
            return Result.fromException(e);
        }
    }

    private Result checkReferencesAndSlot(String patientId, String doctorId,
                                          LocalDateTime when, String ignoreId) {
        if (patients.findById(patientId).isEmpty()) return Result.error("The selected patient no longer exists.");
        if (doctors.findById(doctorId).isEmpty()) return Result.error("The selected doctor no longer exists.");
        if (AppointmentValidator.hasConflict(appointments.getAll(), doctorId, when, ignoreId)) {
            return Result.error(doctorName(doctorId) + " already has an appointment at "
                    + FormatUtil.formatDateTime(when) + ".");
        }
        return Result.ok();
    }

    private String patientName(String id) {
        return patients.findById(id)
                .map((Patient p) -> FormatUtil.formatShortName(p.getFirstName(), p.getLastName()))
                .orElse("Unknown patient");
    }

    private String doctorName(String id) {
        return doctors.findById(id)
                .map((Doctor d) -> FormatUtil.formatDoctorShortName(d.getFirstName(), d.getLastName()))
                .orElse("Unknown doctor");
    }
}
