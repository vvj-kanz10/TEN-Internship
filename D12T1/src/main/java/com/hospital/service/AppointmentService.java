package com.hospital.service;

import com.hospital.exception.BookingException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.model.Appointment;
import com.hospital.model.AppointmentStatus;
import com.hospital.repository.AppointmentDbRepository;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class AppointmentService {
    private final AppointmentDbRepository repository;
    private final NotificationGateway notifications;
    private final Clock clock;
    private final int maxDailyAppointments;

    public AppointmentService(
            AppointmentDbRepository repository,
            NotificationGateway notifications,
            Clock clock,
            int maxDailyAppointments
    ) {
        this.repository = Objects.requireNonNull(repository);
        this.notifications = Objects.requireNonNull(notifications);
        this.clock = Objects.requireNonNull(clock);
        if (maxDailyAppointments <= 0) {
            throw new IllegalArgumentException("maxDailyAppointments must be positive");
        }
        this.maxDailyAppointments = maxDailyAppointments;
    }

    public Appointment bookAppointment(String patientId, String doctorId, LocalDateTime scheduledAt) {
        if (patientId == null || patientId.isBlank()) {
            throw new IllegalArgumentException("patientId must not be blank");
        }
        if (doctorId == null || doctorId.isBlank()) {
            throw new IllegalArgumentException("doctorId must not be blank");
        }
        if (scheduledAt == null || !scheduledAt.isAfter(LocalDateTime.now(clock))) {
            throw new BookingException("Appointment time must be in the future");
        }
        if (!repository.existsPatientById(patientId)) {
            throw new ResourceNotFoundException("Patient not found: " + patientId);
        }
        if (!repository.existsDoctorById(doctorId)) {
            throw new ResourceNotFoundException("Doctor not found: " + doctorId);
        }
        if (repository.isDoctorSlotBooked(doctorId, scheduledAt)) {
            throw new BookingException("Doctor slot already booked");
        }
        long count = repository.countActiveForDoctorOnDate(doctorId, scheduledAt.toLocalDate());
        if (count >= maxDailyAppointments) {
            throw new BookingException("Daily limit reached for doctor: " + doctorId);
        }

        Appointment toSave = new Appointment(
                UUID.randomUUID().toString(),
                patientId,
                doctorId,
                scheduledAt,
                AppointmentStatus.SCHEDULED
        );
        Appointment saved = repository.save(toSave);
        notifications.sendBookingConfirmation(patientId, saved.getId());
        return saved;
    }

    public Appointment cancelAppointment(String appointmentId) {
        if (appointmentId == null || appointmentId.isBlank()) {
            throw new IllegalArgumentException("appointmentId must not be blank");
        }
        Appointment existing = repository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found: " + appointmentId));
        if (existing.getStatus() == AppointmentStatus.CANCELLED) {
            throw new BookingException("Appointment is already cancelled");
        }
        if (existing.getStatus() == AppointmentStatus.COMPLETED) {
            throw new BookingException("Completed appointment cannot be cancelled");
        }
        existing.setStatus(AppointmentStatus.CANCELLED);
        Appointment saved = repository.save(existing);
        notifications.sendCancellationNotice(saved.getPatientId(), saved.getId());
        return saved;
    }

    public List<Appointment> getPatientAppointments(String patientId) {
        if (patientId == null || patientId.isBlank()) {
            throw new IllegalArgumentException("patientId must not be blank");
        }
        return repository.findByPatientId(patientId);
    }
}
