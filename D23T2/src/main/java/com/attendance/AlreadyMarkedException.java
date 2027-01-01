package com.attendance;

public class AlreadyMarkedException extends RuntimeException {
    public AlreadyMarkedException(String id) {
        super("Attendance already marked: " + id);
    }
}
