package com.hospital.data;

import com.hospital.model.Doctor;
import com.hospital.model.Patient;

import java.util.List;
import java.util.Map;

public final class HospitalData {
    private HospitalData() { }

    public static final List<Doctor> DOCTORS = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    // The assessment specifies the doctor records but does not provide a complete patient list.
    // These sample patients make patient search and appointment booking immediately testable.
    public static final Map<Integer, Patient> PATIENTS = Map.of(
            201, new Patient(201, "Rahul", 24, "9876543210"),
            202, new Patient(202, "Ananya", 22, "9876543211"),
            203, new Patient(203, "Aarav", 30, "9876543212"),
            204, new Patient(204, "Meera", 27, "9876543213"),
            205, new Patient(205, "Kabir", 35, "9876543214")
    );
}
