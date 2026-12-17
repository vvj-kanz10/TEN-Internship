package org.example;

import java.util.HashMap;
import java.util.Map;

/** Books one day of appointments. A doctor's slot can be booked once. */
public class BookingService {
    private record SlotKey(Doctor doctor, int slot) {
    }

    private final int slotsPerDay;
    private final Map<SlotKey, Appointment> appointments = new HashMap<>();

    public BookingService(int slotsPerDay) {
        if (slotsPerDay <= 0) {
            throw new IllegalArgumentException("Slots per day must be positive");
        }
        this.slotsPerDay = slotsPerDay;
    }

    public Appointment book(Patient patient, Doctor doctor, int slot) {
        if (patient == null || doctor == null) {
            throw new IllegalArgumentException("Patient and doctor are required");
        }
        if (slot < 1 || slot > slotsPerDay) {
            throw new IllegalArgumentException("Slot must be between 1 and " + slotsPerDay);
        }
        Appointment appointment = new Appointment(patient, doctor, slot);
        if (appointments.putIfAbsent(new SlotKey(doctor, slot), appointment) != null) {
            throw new IllegalStateException("Slot " + slot + " is already booked");
        }
        return appointment;
    }

    public int count() {
        return appointments.size();
    }
}
