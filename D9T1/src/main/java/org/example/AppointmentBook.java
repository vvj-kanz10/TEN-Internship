package org.example;

import java.util.HashMap;
import java.util.Map;

/** Keeps the bookings for one day. Each slot can be booked once. */
public class AppointmentBook {
    private final int slotsPerDay;
    private final Map<Integer, String> bookings = new HashMap<>();

    public AppointmentBook(int slotsPerDay) {
        if (slotsPerDay <= 0) {
            throw new IllegalArgumentException("Slots per day must be positive");
        }
        this.slotsPerDay = slotsPerDay;
    }

    public String book(String patientName, int slot) {
        if (patientName == null || patientName.isBlank()) {
            throw new IllegalArgumentException("Patient name is required");
        }
        if (slot < 1 || slot > slotsPerDay) {
            throw new IllegalArgumentException("Slot must be between 1 and " + slotsPerDay);
        }
        String name = patientName.trim();
        if (bookings.putIfAbsent(slot, name) != null) {
            throw new IllegalStateException("Slot " + slot + " is already booked");
        }
        return "Booked slot " + slot + " for " + name;
    }

    public int freeSlots() {
        return slotsPerDay - bookings.size();
    }
}
