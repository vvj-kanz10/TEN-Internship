package com.attendance;

import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    boolean existsByStudentIdAndDay(String studentId, LocalDate day);
    long countByStudentId(String studentId);
    long countByStudentIdAndStatus(String studentId, Status status);
}
