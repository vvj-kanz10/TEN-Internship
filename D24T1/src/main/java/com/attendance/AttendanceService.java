package com.attendance;

import java.time.Clock;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AttendanceService {
    public record Summary(long total, long present, double percentage) { }

    private final StudentRepository students;
    private final AttendanceRepository attendance;
    private final Clock clock;

    public AttendanceService(StudentRepository students, AttendanceRepository attendance, Clock clock) {
        this.students = students;
        this.attendance = attendance;
        this.clock = clock;
    }

    @Transactional
    public Attendance mark(String studentId, LocalDate day, Status status) {
        requireId(studentId);
        if (day == null || status == null) {
            throw new IllegalArgumentException("Date and status are required");
        }
        if (day.isAfter(LocalDate.now(clock))) {
            throw new IllegalArgumentException("Date cannot be in the future");
        }
        Student student = students.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown student: " + studentId));
        if (attendance.existsByStudentIdAndDay(studentId, day)) {
            throw new IllegalStateException("Already marked");
        }
        return attendance.save(new Attendance(student, day, status));
    }

    public Summary summary(String studentId) {
        requireId(studentId);
        long total = attendance.countByStudentId(studentId);
        if (total == 0) {
            return new Summary(0, 0, 0);
        }
        long present = attendance.countByStudentIdAndStatus(studentId, Status.PRESENT);
        return new Summary(total, present, present * 100.0 / total);
    }

    private static void requireId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Student id is required");
        }
    }
}
