package com.hospital.model;

import java.time.LocalDate;
import java.time.LocalTime;

public record BookAppointmentAction(int patientId, int doctorId, LocalDate date, LocalTime time)
        implements AppointmentAction { }
