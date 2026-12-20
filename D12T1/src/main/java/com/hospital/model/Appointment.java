package com.hospital.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Appointment {
    private final String id;
    private final String patientId;
    private final String doctorId;
    private final LocalDateTime scheduledAt;
    private AppointmentStatus status;

    public Appointment(String id, String patientId, String doctorId, LocalDateTime scheduledAt, AppointmentStatus status) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.patientId = Objects.requireNonNull(patientId, "patientId must not be null");
        this.doctorId = Objects.requireNonNull(doctorId, "doctorId must not be null");
        this.scheduledAt = Objects.requireNonNull(scheduledAt, "scheduledAt must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
    }

    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getDoctorId() { return doctorId; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public AppointmentStatus getStatus() { return status; }

    public void setStatus(AppointmentStatus status) {
        this.status = Objects.requireNonNull(status, "status must not be null");
    }
}
