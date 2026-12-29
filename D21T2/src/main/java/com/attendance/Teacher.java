package com.attendance;

import java.time.LocalDate;

/** A teacher marks attendance for students. */
public class Teacher extends Person {
    public Teacher(String id, String name) {
        super(id, name);
    }

    public void mark(Student student, LocalDate date, Status status) {
        student.mark(new AttendanceRecord(student.id(), date, status));
    }

    @Override
    public String role() {
        return "Teacher";
    }
}
