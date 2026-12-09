package com.hospital.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public record Appointment(
        int id,
        Patient patient,
        Doctor doctor,
        LocalDate date,
        LocalTime time,
        double fee,
        AppointmentStatus status) {

    public Appointment withStatus(AppointmentStatus newStatus) {
        return new Appointment(id, patient, doctor, date, time, fee, newStatus);
    }

    public String display() {
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("hh:mm a");
        return "Appointment ID : " + id + "\n" +
                "Patient Name   : " + patient.name() + "\n" +
                "Doctor Name    : " + doctor.name() + "\n" +
                "Appointment    : " + date.format(dateFormat) + "\n" +
                "Time           : " + time.format(timeFormat) + "\n" +
                "Consultation Fee: Rs." + String.format("%.2f", fee) + "\n" +
                "Status         : " + status;
    }
}
