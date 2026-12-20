package com.hospital.repository;

import com.hospital.exception.SlotConflictException;
import com.hospital.model.Appointment;
import com.hospital.model.AppointmentStatus;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/**
 * Specialized repository adding Set-based slot uniqueness,
 * Map-based doctor indexing, and TreeSet department lookup.
 */
public class AppointmentRepository extends InMemoryGenericRepository<Appointment, String> {
    private final Set<String> activeSlotKeys = new HashSet<>();
    private final Map<String, Set<String>> doctorToAppointmentIds = new HashMap<>();
    private final Set<String> departments = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

    public AppointmentRepository() {
        super(Comparator.naturalOrder());
    }

    public synchronized Appointment book(Appointment appointment) {
        Objects.requireNonNull(appointment, "appointment must not be null");
        if (appointment.getStatus() == AppointmentStatus.SCHEDULED) {
            if (!activeSlotKeys.add(appointment.slotKey())) {
                throw new SlotConflictException(
                        "Doctor " + appointment.getDoctorId() + " already booked at " + appointment.getScheduledAt()
                );
            }
        }
        try {
            Appointment saved = super.save(appointment);
            doctorToAppointmentIds
                    .computeIfAbsent(saved.getDoctorId(), k -> new HashSet<>())
                    .add(saved.getId());
            departments.add(saved.getDepartment());
            return saved;
        } catch (RuntimeException ex) {
            activeSlotKeys.remove(appointment.slotKey());
            throw ex;
        }
    }

    public synchronized Appointment cancel(String appointmentId) {
        Appointment existing = findById(appointmentId)
                .orElseThrow(() -> new com.hospital.exception.EntityNotFoundException(
                        "Appointment not found: " + appointmentId));
        Appointment cancelled = existing.withStatus(AppointmentStatus.CANCELLED);
        super.update(cancelled);
        activeSlotKeys.remove(existing.slotKey());
        return cancelled;
    }

    public synchronized List<Appointment> findByDoctorSorted(String doctorId) {
        if (doctorId == null || doctorId.isBlank()) {
            throw new IllegalArgumentException("doctorId must not be blank");
        }
        Set<String> ids = doctorToAppointmentIds.getOrDefault(doctorId.trim(), Set.of());
        return findBy(a -> ids.contains(a.getId()), Comparator.naturalOrder());
    }

    public synchronized List<Appointment> findByDepartmentSorted(String department) {
        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException("department must not be blank");
        }
        String normalized = department.trim();
        return findBy(a -> a.getDepartment().equalsIgnoreCase(normalized), Comparator.naturalOrder());
    }

    public synchronized long countForDoctorOnDate(String doctorId, LocalDate date) {
        Objects.requireNonNull(date, "date must not be null");
        return findByDoctorSorted(doctorId).stream()
                .filter(a -> a.getStatus() == AppointmentStatus.SCHEDULED)
                .filter(a -> a.getScheduledAt().toLocalDate().equals(date))
                .count();
    }

    public synchronized Set<String> listDepartments() {
        return Set.copyOf(departments);
    }

    public synchronized boolean isSlotTaken(String doctorId, java.time.LocalDateTime scheduledAt) {
        return activeSlotKeys.contains(doctorId + "|" + scheduledAt);
    }
}
