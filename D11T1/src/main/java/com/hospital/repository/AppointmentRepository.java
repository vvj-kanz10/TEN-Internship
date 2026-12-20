package com.hospital.repository;

import com.hospital.entity.Appointment;
import com.hospital.entity.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    @Query("""
            SELECT a FROM Appointment a
            JOIN FETCH a.patient p
            JOIN FETCH a.doctor d
            WHERE d.id = :doctorId
              AND a.scheduledAt BETWEEN :start AND :end
              AND a.status = :status
            ORDER BY a.scheduledAt ASC
            """)
    List<Appointment> findDoctorScheduleInWindow(
            @Param("doctorId") Long doctorId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("status") AppointmentStatus status
    );

    @Query("""
            SELECT COUNT(a) > 0 FROM Appointment a
            WHERE a.doctor.id = :doctorId
              AND a.scheduledAt = :slot
              AND a.status = com.hospital.entity.AppointmentStatus.SCHEDULED
            """)
    boolean isSlotBooked(@Param("doctorId") Long doctorId, @Param("slot") LocalDateTime slot);

    @Query("""
            SELECT a FROM Appointment a
            JOIN FETCH a.doctor d
            WHERE LOWER(d.department) = LOWER(:department)
            ORDER BY a.scheduledAt ASC
            """)
    List<Appointment> findByDepartment(@Param("department") String department);
}
