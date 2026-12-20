package com.hospital.repository;

import com.hospital.model.Appointment;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentDbRepository {
    boolean existsPatientById(String patientId);
    boolean existsDoctorById(String doctorId);
    boolean isDoctorSlotBooked(String doctorId, LocalDateTime scheduledAt);
    long countActiveForDoctorOnDate(String doctorId, LocalDate date);
    Appointment save(Appointment appointment);
    Optional<Appointment> findById(String id);
    List<Appointment> findByPatientId(String patientId);
}
