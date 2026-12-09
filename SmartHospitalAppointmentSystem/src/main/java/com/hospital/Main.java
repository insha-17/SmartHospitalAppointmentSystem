package com.hospital;

import com.hospital.model.*;
import com.hospital.service.HospitalService;
import com.hospital.service.ReportService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final HospitalService hospital = new HospitalService();
    private static final ReportService reports = new ReportService();
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    public static void main(String[] args) {
        String banner = """
                =====================================
                   HOSPITAL APPOINTMENT MANAGEMENT
                =====================================
                """;
        System.out.println(banner);
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter Your Choice: ");
            // Switch expression (Java 14+) keeps menu dispatch concise.
            running = switch (choice) {
                case 1 -> { hospital.displayAllDoctors(); yield true; }
                case 2 -> { searchDoctor(); yield true; }
                case 3 -> { searchPatient(); yield true; }
                case 4 -> { bookAppointment(); yield true; }
                case 5 -> { hospital.displayAllAppointments(); yield true; }
                case 6 -> { searchAppointment(); yield true; }
                case 7 -> { cancelAppointment(); yield true; }
                case 8 -> { hospital.displayTodaysAppointments(); yield true; }
                case 9 -> { reports.generateReport(hospital.getAppointmentsSnapshot(), hospital.getDoctors()); yield true; }
                case 10 -> { reports.generateAsyncReport(hospital.getAppointmentsSnapshot(), hospital.getDoctors()); yield true; }
                case 11 -> { System.out.println("Thank you for using the system!"); yield false; }
                case 12 -> { hospital.displayDoctorsWithFeeAbove600(); yield true; }
                case 13 -> { hospital.displayDoctorsSortedByFee(); yield true; }
                default -> { System.out.println("Invalid choice. Please select 1-13."); yield true; }
            };
        }
    }

    private static void printMenu() {
        System.out.println("\n1. Display All Doctors");
        System.out.println("2. Search Doctor By Specialization");
        System.out.println("3. Search Patient By ID");
        System.out.println("4. Book Appointment");
        System.out.println("5. Display All Appointments");
        System.out.println("6. Search Appointment By ID");
        System.out.println("7. Cancel Appointment");
        System.out.println("8. Display Today's Appointments");
        System.out.println("9. Generate Hospital Report");
        System.out.println("10. Generate Async Report");
        System.out.println("11. Exit");
        System.out.println("12. Filter Doctors With Fee Above Rs.600");
        System.out.println("13. Sort Doctors By Consultation Fee");
    }

    private static void searchDoctor() {
        System.out.print("Enter specialization: ");
        String specialization = SCANNER.nextLine().strip();
        if (specialization.isBlank()) {
            System.out.println("Specialization cannot be blank.");
            return;
        }
        hospital.searchDoctorsBySpecialization(specialization);
    }

    private static void searchPatient() {
        hospital.searchPatient(readInt("Enter Patient ID: "));
    }

    private static void bookAppointment() {
        System.out.println("\n========== BOOK APPOINTMENT ==========");
        int patientId = readInt("Enter Patient ID: ");
        int doctorId = readInt("Enter Doctor ID: ");
        LocalDate date = readDate("Enter Date (yyyy-MM-dd): ");
        LocalTime time = readTime("Enter Time (HH:mm, 24-hour): ");

        AppointmentAction action = new BookAppointmentAction(patientId, doctorId, date, time);
        if (action instanceof BookAppointmentAction booking) {
            hospital.bookAppointment(booking.patientId(), booking.doctorId(), booking.date(), booking.time())
                    .ifPresent(appointment -> {
                        System.out.println("\n========== CONFIRMATION ==========");
                        System.out.println(appointment.display());
                        System.out.println("\nAppointment booked successfully!");
                    });
        }
    }

    private static void searchAppointment() {
        hospital.displayAppointment(readInt("Enter Appointment ID: "));
    }

    private static void cancelAppointment() {
        int appointmentId = readInt("Enter Appointment ID to cancel: ");
        // Sealed interface + pattern matching (Java 17 instanceof pattern variable).
        AppointmentAction action = new CancelAppointmentAction(appointmentId);
        if (action instanceof CancelAppointmentAction cancelAction) {
            hospital.cancelAppointment(cancelAction.appointmentId());
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().strip();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().strip();
            try {
                LocalDate date = LocalDate.parse(value);
                if (date.isBefore(LocalDate.now())) {
                    System.out.println("Appointment date cannot be in the past. Please try again.");
                    continue;
                }
                return date;
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid date. Please use yyyy-MM-dd (example: 2026-12-10). Try again.");
            }
        }
    }

    private static LocalTime readTime(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SCANNER.nextLine().strip();
            try {
                return LocalTime.parse(value, TIME_FORMAT);
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid time. Use 24-hour format, e.g. 10:30 or 14:15. Try again.");
            }
        }
    }
}
