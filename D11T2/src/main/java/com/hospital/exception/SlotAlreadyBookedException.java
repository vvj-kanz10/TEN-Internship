package com.hospital.exception;

public class SlotAlreadyBookedException extends RuntimeException {
    public SlotAlreadyBookedException(String doctor, String slot) {
        super("Doctor " + doctor + " is already booked at " + slot);
    }
}
