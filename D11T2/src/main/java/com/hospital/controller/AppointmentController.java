package com.hospital.controller;

import com.hospital.exception.AppointmentNotFoundException;
import com.hospital.exception.InvalidAppointmentException;
import com.hospital.exception.SlotAlreadyBookedException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/v1/appointments")
public class AppointmentController {
    private static final Logger log = LoggerFactory.getLogger(AppointmentController.class);
    private final Map<String, BookingPayload> bookings = new ConcurrentHashMap<>();

    public record BookingPayload(
            @NotBlank String id,
            @NotBlank String doctorName,
            @NotNull LocalDateTime slot
    ) {}

    @PostMapping
    public ResponseEntity<BookingPayload> create(@Valid @RequestBody BookingPayload payload) {
        if (payload.slot().isBefore(LocalDateTime.now())) {
            throw new InvalidAppointmentException("Appointment slot must be in the future");
        }
        boolean taken = bookings.values().stream()
                .anyMatch(b -> b.doctorName().equalsIgnoreCase(payload.doctorName()) && b.slot().equals(payload.slot()));
        if (taken) {
            throw new SlotAlreadyBookedException(payload.doctorName(), payload.slot().toString());
        }
        bookings.put(payload.id(), payload);
        log.info("Created appointment id={} doctor={}", payload.id(), payload.doctorName());
        return ResponseEntity.status(HttpStatus.CREATED).body(payload);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingPayload> get(@PathVariable String id) {
        BookingPayload found = bookings.get(id);
        if (found == null) {
            throw new AppointmentNotFoundException(id);
        }
        return ResponseEntity.ok(found);
    }
}
