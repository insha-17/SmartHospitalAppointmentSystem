package com.hospital.model;

public record Patient(int id, String name, int age, String phone) {
    @Override
    public String toString() {
        return String.format("ID: %d | Name: %s | Age: %d | Phone: %s", id, name, age, phone);
    }
}
