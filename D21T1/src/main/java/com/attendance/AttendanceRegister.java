package com.attendance;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/** Stores attendance in memory, grouped by student and date. */
public class AttendanceRegister {
    private final Map<String, Map<LocalDate, Status>> data = new HashMap<>();
    private int size;

    public void mark(AttendanceRecord record) {
        Map<LocalDate, Status> days = data.computeIfAbsent(record.studentId(), id -> new HashMap<>());
        if (days.putIfAbsent(record.date(), record.status()) != null) {
            throw new IllegalStateException(
                    "Already marked: " + record.studentId() + " on " + record.date());
        }
        size++;
    }

    public double percentage(String studentId) {
        Map<LocalDate, Status> days = data.get(studentId);
        if (days == null) {
            throw new IllegalArgumentException("Unknown student: " + studentId);
        }
        long present = days.values().stream().filter(s -> s == Status.PRESENT).count();
        return present * 100.0 / days.size();
    }

    public long countBelow(double minimum) {
        return data.keySet().stream().filter(id -> percentage(id) < minimum).count();
    }

    public int size() {
        return size;
    }
}
