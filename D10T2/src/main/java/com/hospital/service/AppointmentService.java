package com.hospital.service;

import com.hospital.dto.AppointmentResponse;
import com.hospital.dto.CreateAppointmentRequest;
import com.hospital.model.AppointmentStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AppointmentService {
    private final Map<String, AppointmentResponse> store = new ConcurrentHashMap<>();

    public AppointmentResponse create(CreateAppointmentRequest req) {
        String id = UUID.randomUUID().toString();
        boolean conflict = store.values().stream()
                .filter(a -> a.status() == AppointmentStatus.SCHEDULED)
                .anyMatch(a -> a.doctorName().equalsIgnoreCase(req.doctorName().trim())
                        && a.appointmentTime().equals(req.appointmentTime()));
        if (conflict) {
            throw new IllegalStateException("Slot already booked for Dr. " + req.doctorName());
        }
        AppointmentResponse response = new AppointmentResponse(
                id,
                req.patientName().trim(),
                req.patientEmail().trim().toLowerCase(),
                req.doctorName().trim(),
                req.department().trim(),
                req.appointmentTime(),
                AppointmentStatus.SCHEDULED,
                req.reason() == null ? "" : req.reason().trim()
        );
        store.put(id, response);
        return response;
    }

    public AppointmentResponse getById(String id) {
        AppointmentResponse found = store.get(id);
        if (found == null) {
            throw new NoSuchElementException("Appointment not found: " + id);
        }
        return found;
    }

    public List<AppointmentResponse> search(
            String department,
            String doctor,
            AppointmentStatus status,
            LocalDate date,
            int page,
            int size
    ) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);
        return store.values().stream()
                .filter(a -> department == null || department.isBlank() || a.department().equalsIgnoreCase(department.trim()))
                .filter(a -> doctor == null || doctor.isBlank() || a.doctorName().toLowerCase().contains(doctor.trim().toLowerCase()))
                .filter(a -> status == null || a.status() == status)
                .filter(a -> date == null || a.appointmentTime().toLocalDate().equals(date))
                .sorted(Comparator.comparing(AppointmentResponse::appointmentTime))
                .skip((long) safePage * safeSize)
                .limit(safeSize)
                .toList();
    }

    public AppointmentResponse cancel(String id) {
        AppointmentResponse existing = getById(id);
        AppointmentResponse updated = new AppointmentResponse(
                existing.id(),
                existing.patientName(),
                existing.patientEmail(),
                existing.doctorName(),
                existing.department(),
                existing.appointmentTime(),
                AppointmentStatus.CANCELLED,
                existing.reason()
        );
        store.put(id, updated);
        return updated;
    }

    public void delete(String id) {
        if (store.remove(id) == null) {
            throw new NoSuchElementException("Appointment not found: " + id);
        }
    }
}
