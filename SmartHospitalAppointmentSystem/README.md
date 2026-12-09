# Smart Hospital Appointment Management System

A console-based Java application for Assessment 2C. It uses Core Java only: no database, build tool, or third-party dependencies are required.

## Requirements
- JDK 17 or later
- IntelliJ IDEA (or any Java IDE)

## Open in IntelliJ IDEA
1. Extract the ZIP file.
2. In IntelliJ IDEA, choose **File → Open** and select the `SmartHospitalAppointmentSystem` folder.
3. Open **File → Project Structure → Project** and set the Project SDK to JDK 17 or later.
4. In the Project panel, open `src/main/java/com/hospital/Main.java`.
5. Click the green Run icon beside `main()`.

## Compile and run from a terminal
Run these commands from the project root.

### Windows PowerShell
```powershell
$files = Get-ChildItem -Recurse src/main/java -Filter *.java | ForEach-Object { $_.FullName }
javac --release 17 -d out $files
java -cp out com.hospital.Main
```

### macOS / Linux
```bash
javac --release 17 -d out $(find src/main/java -name "*.java")
java -cp out com.hospital.Main
```

## Project structure
```text
SmartHospitalAppointmentSystem/
├── README.md
└── src/main/java/com/hospital/
    ├── Main.java
    ├── data/HospitalData.java
    ├── model/
    │   ├── Appointment.java
    │   ├── AppointmentAction.java
    │   ├── AppointmentStatus.java
    │   ├── BookAppointmentAction.java
    │   ├── CancelAppointmentAction.java
    │   ├── Doctor.java
    │   └── Patient.java
    └── service/
        ├── HospitalService.java
        └── ReportService.java
```

## Menu
1. Display all doctors
2. Search doctor by specialization
3. Search patient by ID
4. Book appointment
5. Display all appointments
6. Search appointment by ID
7. Cancel appointment
8. Display today's appointments
9. Generate hospital report
10. Generate asynchronous report
11. Exit
12. Filter doctors with fee above Rs.600
13. Sort doctors by consultation fee

Options 12 and 13 are included because the PDF requires fee filtering and sorting but does not give them separate entries in its sample menu.

## Assessment coverage

### Module 1 — Doctor & Patient Management
- Display doctors and search by specialization
- Search patients by ID
- Filter fees above Rs.600 and sort by fee
- Predefined records stored with `List.of()` and `Map.of()`
- Records, lambda expressions, `Predicate`, `Function`, `Consumer`, `Supplier`, method references and Stream API

### Module 2 — Appointment Booking & Management
- Book by Patient ID and Doctor ID; fee is taken from the selected doctor
- Search, display and cancel appointments; display today's appointments
- Prevent duplicate active bookings for the same doctor/date/time
- Validate doctor and patient IDs using `Optional`
- `LocalDate`, `LocalTime`, records, switch expressions, sealed interface, pattern matching, `strip()` and `isBlank()`
- Invalid date/time input is re-prompted; past appointment dates are rejected

### Module 3 — Hospital Analytics & Async Report
- Total, booked and cancelled appointment counts
- Revenue calculated from booked appointments only
- Highest-appointment doctor and doctor-wise appointment grouping
- Asynchronous appointment statistics and revenue calculations
- `Callable`, `Future`, `ExecutorService`, `CompletableFuture`, `thenApply()` and `thenAccept()`
- Text Blocks and `var`

## Test data
The assessment provides doctor data but does not specify a full patient list. Five sample patients are supplied so search and booking can be tested. Patient ID `201` is Rahul, matching the sample booking shown in the PDF.

Suggested booking test:
- Patient ID: `201`
- Doctor ID: `101`
- Date: today or a future date in `yyyy-MM-dd` format (for example `2026-12-10`)
- Time: `10:30` (24-hour `HH:mm`)

## Reporting interpretation
- Total appointments includes both booked and cancelled records.
- Doctor-wise appointment counts and highest-appointment doctor include both booked and cancelled records because the assessment says to group appointments, without limiting that grouping to booked appointments.
- Revenue includes booked appointments only; cancelled appointments do not generate revenue.

## Notes
- Data is stored in memory. Restarting the program resets appointments and the appointment ID counter.
- Appointment IDs start at `5001`.
- Appointment display uses `dd-MM-yyyy` and 12-hour time with AM/PM, matching the sample output style in the assessment PDF.
