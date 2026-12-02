package com.infirmary.controller;

import com.infirmary.controller.AppointmentController.Row;
import com.infirmary.model.Appointment.Status;
import com.infirmary.validation.PatientValidator;
import com.infirmary.validation.PatientValidator.Result;

import java.util.List;
import java.util.Optional;

/**
 * The MediQu UI has no separate queue screen: the queue IS the Status column
 * (PENDING -> ONGOING -> DONE). This class drives that flow per doctor, so a
 * "Call next" / "Done" button can be added to the Appointments screen or to
 * QueueManagementScreen later.
 */
public class QueueController {

    private final AppointmentController appointments;

    public QueueController(AppointmentController appointments) {
        this.appointments = appointments;
    }

    /** Patients waiting for this doctor, earliest first. */
    public List<Row> getWaiting(String doctorId) {
        return appointments.getRows().stream()
                .filter(r -> r.getDoctorId().equals(doctorId) && r.getStatusValue() == Status.PENDING)
                .toList();
    }

    /** The patient this doctor is seeing right now, if any. */
    public Optional<Row> getCurrent(String doctorId) {
        return appointments.getRows().stream()
                .filter(r -> r.getDoctorId().equals(doctorId) && r.getStatusValue() == Status.ONGOING)
                .findFirst();
    }

    /** Moves the next waiting patient to ONGOING. */
    public Result callNext(String doctorId) {
        if (PatientValidator.isBlank(doctorId)) return Result.error("Please select a doctor.");
        List<Row> waiting = getWaiting(doctorId);
        if (waiting.isEmpty()) return Result.error("No patients are waiting.");
        return appointments.changeStatus(waiting.get(0).getId(), Status.ONGOING);
    }

    /** Moves the current patient to DONE. */
    public Result completeCurrent(String doctorId) {
        if (PatientValidator.isBlank(doctorId)) return Result.error("Please select a doctor.");
        Optional<Row> current = getCurrent(doctorId);
        if (current.isEmpty()) return Result.error("This doctor is not seeing anyone right now.");
        return appointments.changeStatus(current.get().getId(), Status.DONE);
    }
}
