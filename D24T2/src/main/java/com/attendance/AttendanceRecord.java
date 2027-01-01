package com.attendance;

import java.time.LocalDate;

/** One student on one day. Bad data is rejected as soon as it is created. */
public record AttendanceRecord(String id, String studentId, LocalDate date, Status status) {
    public AttendanceRecord {
        if (studentId == null || !studentId.matches("S\\d{4,6}")) {
            throw new IllegalArgumentException("Student id must look like S0001");
        }
        if (date == null || status == null) {
            throw new IllegalArgumentException("Date and status are required");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Date cannot be in the future: " + date);
        }
        id = studentId + "_" + date;
    }

    public static AttendanceRecord of(String studentId, LocalDate date, Status status) {
        return new AttendanceRecord(null, studentId, date, status);
    }
}
