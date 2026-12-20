package com.hospital.service;

import com.hospital.config.AppConfig;
import com.hospital.model.Appointment;
import com.hospital.model.AppointmentStatus;
import com.hospital.repository.AppointmentRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class BookingService {
    private final AppointmentRepository repository;
    private final AppConfig config;

    public BookingService(AppointmentRepository repository, AppConfig config) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.config = Objects.requireNonNull(config, "config must not be null");
    }

    public Appointment schedule(
            String id,
            String patientId,
            String patientName,
            String doctorId,
            String department,
            LocalDateTime scheduledAt,
            String reason
    ) {
        Objects.requireNonNull(scheduledAt, "scheduledAt must not be null");
        if (scheduledAt.isBefore(LocalDateTime.now(config.getTimezone()).minusMinutes(1))) {
            throw new IllegalArgumentException("Cannot book appointment in the past");
        }
        long existingCount = repository.countForDoctorOnDate(doctorId, scheduledAt.toLocalDate());
        if (existingCount >= config.getMaxAppointmentsPerDoctorPerDay()) {
            throw new IllegalStateException("Doctor daily appointment cap reached: " + config.getMaxAppointmentsPerDoctorPerDay());
        }
        Appointment appt = new Appointment(
                id, patientId, patientName, doctorId, department, scheduledAt, AppointmentStatus.SCHEDULED, reason
        );
        return repository.book(appt);
    }

    public Appointment cancel(String id) {
        return repository.cancel(id);
    }

    public List<Appointment> getSchedule() {
        return repository.findAllSorted();
    }

    public List<Appointment> getDoctorSchedule(String doctorId) {
        return repository.findByDoctorSorted(doctorId);
    }
}
