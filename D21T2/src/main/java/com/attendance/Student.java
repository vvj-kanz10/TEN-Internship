package com.attendance;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/** Base student. Subclasses decide the minimum attendance they need. */
public abstract class Student extends Person implements Reportable {
    private final Map<LocalDate, Status> days = new HashMap<>();
    private int present;

    protected Student(String id, String name) {
        super(id, name);
    }

    public void mark(AttendanceRecord record) {
        if (!id().equals(record.studentId())) {
            throw new IllegalArgumentException("Record belongs to another student");
        }
        if (days.putIfAbsent(record.date(), record.status()) != null) {
            throw new IllegalStateException("Already marked: " + id() + " on " + record.date());
        }
        if (record.status() == Status.PRESENT) {
            present++;
        }
    }

    public double percentage() {
        return days.isEmpty() ? 0 : present * 100.0 / days.size();
    }

    public int totalDays() {
        return days.size();
    }

    public abstract double minimumPercentage();

    public boolean isEligible() {
        return !days.isEmpty() && percentage() >= minimumPercentage();
    }

    @Override
    public String report() {
        return String.format("%s %s (%s): %.1f%%, needs %.0f%%, %s",
                id(), name(), role(), percentage(), minimumPercentage(),
                isEligible() ? "eligible" : "shortage");
    }
}
