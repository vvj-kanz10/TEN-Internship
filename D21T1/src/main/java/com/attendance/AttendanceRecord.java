package com.attendance;

import java.time.LocalDate;

/** One student on one day. Bad data is rejected as soon as it is created. */
public record AttendanceRecord(String studentId, LocalDate date, Status status) {
    public AttendanceRecord {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Student id is required");
        }
        if (date == null || status == null) {
            throw new IllegalArgumentException("Date and status are required");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date cannot be in the future: " + date);
        }
    }
}
