package com.infirmary.service;

import com.infirmary.model.Appointment;
import com.infirmary.model.Patient;
import com.infirmary.model.Doctor;
import com.infirmary.model.AppointmentStatus;
import com.infirmary.model.PriorityLevel;

import java.time.LocalDate;
import java.time.LocalTime;

public class AppointmentService {

    public Appointment createAppointment(
            int appointmentId,
            Patient patient,
            Doctor doctor,
            LocalDate date,
            LocalTime time,
            PriorityLevel priorityLevel) {

        return new Appointment(
            appointmentId,
            patient,
            doctor,
            date,
            time,
            AppointmentStatus.PENDING,
            priorityLevel
        );
    }

    public void rescheduleAppointment(Appointment appointment, LocalDate newDate, LocalTime newTime) {
        appointment.schedule(newDate, newTime);
    }

    public void cancelAppointment(Appointment appointment) {
        appointment.cancel();
    }

    public void updateAppointmentStatus(Appointment appointment, AppointmentStatus newStatus) {
        appointment.setStatus(newStatus);
    }

}