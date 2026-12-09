package com.hospital.service;

import com.hospital.model.Appointment;
import com.hospital.model.AppointmentStatus;
import com.hospital.model.Doctor;

import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class ReportService {

    public void generateReport(List<Appointment> appointments, List<Doctor> doctors) {
        long total = appointments.size();
        long booked = appointments.stream().filter(a -> a.status() == AppointmentStatus.BOOKED).count();
        long cancelled = appointments.stream().filter(a -> a.status() == AppointmentStatus.CANCELLED).count();
        double revenue = appointments.stream()
                .filter(a -> a.status() == AppointmentStatus.BOOKED)
                .mapToDouble(Appointment::fee)
                .sum();

        // The assessment asks for appointments grouped by doctor, so both booked and
        // cancelled records are included in appointment counts. Revenue includes booked only.
        Map<String, Long> doctorCounts = appointments.stream()
                .collect(Collectors.groupingBy(a -> a.doctor().name(), Collectors.counting()));

        String topDoctor = doctorCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey() + " (" + e.getValue() + ")")
                .orElse("No appointments yet");

        System.out.println("\n========== HOSPITAL REPORT ==========");
        System.out.println("Total Appointments    : " + total);
        System.out.println("Booked Appointments   : " + booked);
        System.out.println("Cancelled Appointments: " + cancelled);
        System.out.printf("Total Revenue          : Rs.%.2f%n", revenue);
        System.out.println("Doctor with most appointments: " + topDoctor);
        System.out.println("\nDoctor Wise Appointments:");
        doctors.forEach(d -> System.out.printf("%-15s : %d%n", d.name(), doctorCounts.getOrDefault(d.name(), 0L)));
        System.out.println("\nReport Generated Successfully!");
    }

    public void generateAsyncReport(List<Appointment> source, List<Doctor> doctors) {
        // Take one immutable snapshot so every background task reads the same data.
        var appointments = List.copyOf(source); // Java 10 local-variable type inference (var)
        ExecutorService executor = Executors.newFixedThreadPool(3);

        try {
            // Callable + Future: calculate total count asynchronously.
            Callable<Long> totalTask = () -> (long) appointments.size();
            Future<Long> totalFuture = executor.submit(totalTask);

            // Async task 1: appointment statistics and doctor-wise grouping.
            CompletableFuture<String> statisticsFuture = CompletableFuture.supplyAsync(() -> {
                long booked = appointments.stream().filter(a -> a.status() == AppointmentStatus.BOOKED).count();
                long cancelled = appointments.stream().filter(a -> a.status() == AppointmentStatus.CANCELLED).count();
                Map<String, Long> counts = appointments.stream()
                        .collect(Collectors.groupingBy(a -> a.doctor().name(), Collectors.counting()));
                String topDoctor = counts.entrySet().stream()
                        .max(Map.Entry.comparingByValue())
                        .map(e -> e.getKey() + " (" + e.getValue() + ")")
                        .orElse("No appointments yet");

                StringBuilder result = new StringBuilder();
                result.append("Booked appointments: ").append(booked)
                        .append("\nCancelled appointments: ").append(cancelled)
                        .append("\nDoctor with most appointments: ").append(topDoctor)
                        .append("\nDoctor-wise appointments:\n");
                doctors.forEach(d -> result.append("  ").append(d.name()).append(" : ")
                        .append(counts.getOrDefault(d.name(), 0L)).append('\n'));
                return result.toString();
            }, executor);

            // Async task 2: calculate revenue from booked appointments only.
            CompletableFuture<Double> revenueFuture = CompletableFuture.supplyAsync(() ->
                    appointments.stream()
                            .filter(a -> a.status() == AppointmentStatus.BOOKED)
                            .mapToDouble(Appointment::fee)
                            .sum(), executor);

            long totalCount = totalFuture.get();
            CompletableFuture<String> combinedReport = statisticsFuture.thenCombine(
                    revenueFuture,
                    (statistics, revenue) -> "\n========== ASYNC HOSPITAL REPORT ==========\n" +
                            "Total appointments: " + totalCount + "\n" + statistics +
                            String.format("Total revenue: Rs.%.2f%n", revenue) +
                            "Async report generated successfully!"
            );

            // thenApply transforms the report; thenAccept consumes/displays the result.
            combinedReport
                    .thenApply(report -> report + "\n[All asynchronous calculations completed]")
                    .thenAccept(System.out::println)
                    .join();

        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            System.out.println("Async report interrupted. Please try again.");
        } catch (ExecutionException | CompletionException ex) {
            System.out.println("Could not generate async report: " + ex.getMessage());
        } finally {
            executor.shutdown();
        }
    }
}
