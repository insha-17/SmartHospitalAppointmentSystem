package com.hospital.model;

public record Doctor(int id, String name, String specialization, double fee) {
    @Override
    public String toString() {
        return String.format("%-6d %-15s %-18s Rs.%.2f", id, name, specialization, fee);
    }
}
