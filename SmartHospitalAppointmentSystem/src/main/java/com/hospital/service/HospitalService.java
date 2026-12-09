package com.hospital.service;

import com.hospital.data.HospitalData;
import com.hospital.model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Function;
import java.util.function.Supplier;

public class HospitalService {
    private final List<Doctor> doctors = HospitalData.DOCTORS;
    private final Map<Integer, Patient> patients = HospitalData.PATIENTS;
    private final List<Appointment> appointments = new ArrayList<>();
    private final AtomicInteger nextAppointmentId = new AtomicInteger(5001);

    public void displayAllDoctors() {
        System.out.println("\nID     Doctor Name     Specialization     Fee");
        Supplier<List<Doctor>> doctorSupplier = () -> doctors;
        Function<Doctor, String> doctorFormatter = d -> String.format("%-6d %-15s %-18s Rs.%.2f",
                d.id(), d.name(), d.specialization(), d.fee());
        doctorSupplier.get().stream().map(doctorFormatter).forEach(System.out::println);
    }

    public void searchDoctorsBySpecialization(String specialization) {
        String search = specialization.strip();
        Predicate<Doctor> matches = d -> d.specialization().equalsIgnoreCase(search);
        List<Doctor> found = doctors.stream().filter(matches).toList();
        if (found.isEmpty()) System.out.println("No doctors found for specialization: " + search);
        else found.forEach(System.out::println);
    }

    public Optional<Patient> findPatient(int patientId) {
        return Optional.ofNullable(patients.get(patientId));
    }

    public Optional<Doctor> findDoctor(int doctorId) {
        return doctors.stream().filter(d -> d.id() == doctorId).findFirst();
    }

    public void searchPatient(int patientId) {
        findPatient(patientId).ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Patient not found: " + patientId));
    }

    public void displayDoctorsWithFeeAbove600() {
        System.out.println("\nDoctors with consultation fee above Rs.600:");
        doctors.stream().filter(d -> d.fee() > 600).forEach(System.out::println);
    }

    public void displayDoctorsSortedByFee() {
        System.out.println("\nDoctors sorted by consultation fee:");
        doctors.stream().sorted(Comparator.comparingDouble(Doctor::fee)).forEach(System.out::println);
    }

    public Optional<Appointment> bookAppointment(int patientId, int doctorId, LocalDate date, LocalTime time) {
        Optional<Patient> patient = findPatient(patientId);
        Optional<Doctor> doctor = findDoctor(doctorId);

        if (patient.isEmpty()) {
            System.out.println("Invalid Patient ID.");
            return Optional.empty();
        }
        if (doctor.isEmpty()) {
            System.out.println("Invalid Doctor ID.");
            return Optional.empty();
        }
        if (date == null || time == null || date.isBefore(LocalDate.now())) {
            System.out.println("Please enter a valid date (today or a future date) and time.");
            return Optional.empty();
        }

        boolean duplicate = appointments.stream().anyMatch(a ->
                a.status() == AppointmentStatus.BOOKED &&
                a.doctor().id() == doctorId && a.date().equals(date) && a.time().equals(time));
        if (duplicate) {
            System.out.println("This doctor already has a booked appointment at that date and time.");
            return Optional.empty();
        }

        Appointment appointment = new Appointment(nextAppointmentId.getAndIncrement(),
                patient.get(), doctor.get(), date, time, doctor.get().fee(), AppointmentStatus.BOOKED);
        appointments.add(appointment);
        return Optional.of(appointment);
    }

    public Optional<Appointment> findAppointment(int appointmentId) {
        return appointments.stream().filter(a -> a.id() == appointmentId).findFirst();
    }

    public void displayAppointment(int appointmentId) {
        findAppointment(appointmentId).ifPresentOrElse(
                a -> System.out.println(a.display()),
                () -> System.out.println("Appointment not found: " + appointmentId));
    }

    public void displayAllAppointments() {
        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        appointments.forEach(a -> System.out.println("\n" + a.display() + "\n------------------------------"));
    }

    public boolean cancelAppointment(int appointmentId) {
        Optional<Appointment> found = findAppointment(appointmentId);
        if (found.isEmpty()) {
            System.out.println("Appointment not found: " + appointmentId);
            return false;
        }
        Appointment current = found.get();
        if (current.status() == AppointmentStatus.CANCELLED) {
            System.out.println("Appointment is already cancelled.");
            return false;
        }
        int index = appointments.indexOf(current);
        appointments.set(index, current.withStatus(AppointmentStatus.CANCELLED));
        System.out.println("Appointment cancelled successfully.");
        return true;
    }

    public void displayTodaysAppointments() {
        List<Appointment> todays = appointments.stream()
                .filter(a -> a.date().equals(LocalDate.now()))
                .toList();
        if (todays.isEmpty()) System.out.println("No appointments scheduled for today.");
        else todays.forEach(a -> System.out.println("\n" + a.display()));
    }

    public List<Appointment> getAppointmentsSnapshot() {
        return List.copyOf(appointments);
    }

    public List<Doctor> getDoctors() { return doctors; }

    // Demonstrates a Consumer parameter for reusable appointment output.
    public void consumeAppointments(Consumer<Appointment> consumer) {
        appointments.forEach(consumer);
    }
}
