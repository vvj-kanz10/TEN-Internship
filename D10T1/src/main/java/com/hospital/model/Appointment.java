package com.hospital.model;

import java.time.LocalDateTime;
import java.util.Objects;

public final class Appointment implements Identifiable<String>, Comparable<Appointment> {
    private final String id;
    private final String patientId;
    private final String patientName;
    private final String doctorId;
    private final String department;
    private final LocalDateTime scheduledAt;
    private final AppointmentStatus status;
    private final String reason;

    public Appointment(
            String id,
            String patientId,
            String patientName,
            String doctorId,
            String department,
            LocalDateTime scheduledAt,
            AppointmentStatus status,
            String reason
    ) {
        this.id = requireNonBlank(id, "id");
        this.patientId = requireNonBlank(patientId, "patientId");
        this.patientName = requireNonBlank(patientName, "patientName");
        this.doctorId = requireNonBlank(doctorId, "doctorId");
        this.department = requireNonBlank(department, "department");
        this.scheduledAt = Objects.requireNonNull(scheduledAt, "scheduledAt must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.reason = reason == null ? "" : reason.trim();
    }

    private static String requireNonBlank(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    @Override
    public String getId() { return id; }
    public String getPatientId() { return patientId; }
    public String getPatientName() { return patientName; }
    public String getDoctorId() { return doctorId; }
    public String getDepartment() { return department; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public AppointmentStatus getStatus() { return status; }
    public String getReason() { return reason; }

    public String slotKey() {
        return doctorId + "|" + scheduledAt;
    }

    public Appointment withStatus(AppointmentStatus newStatus) {
        return new Appointment(id, patientId, patientName, doctorId, department, scheduledAt, newStatus, reason);
    }

    @Override
    public int compareTo(Appointment other) {
        int cmp = this.scheduledAt.compareTo(other.scheduledAt);
        if (cmp != 0) {
            return cmp;
        }
        return this.id.compareTo(other.id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Appointment that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format(
                "Appointment{id='%s', patient='%s', doctor='%s', dept='%s', at=%s, status=%s}",
                id, patientName, doctorId, department, scheduledAt, status
        );
    }
}
