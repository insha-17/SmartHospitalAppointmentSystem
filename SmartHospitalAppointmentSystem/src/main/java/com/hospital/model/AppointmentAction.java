package com.hospital.model;

// Sealed interface demonstrates Java's sealed-type feature.
public sealed interface AppointmentAction permits BookAppointmentAction, CancelAppointmentAction { }
