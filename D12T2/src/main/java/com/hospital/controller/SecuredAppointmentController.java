package com.hospital.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class SecuredAppointmentController {

    @GetMapping("/appointments/doctors")
    public ResponseEntity<List<String>> listDoctors() {
        return ResponseEntity.ok(List.of("Dr. Rao (Cardiology)", "Dr. Menon (Orthopedics)"));
    }

    @PostMapping("/appointments")
    @PreAuthorize("hasAnyRole('PATIENT', 'ADMIN')")
    public ResponseEntity<Map<String, String>> book(Authentication auth) {
        return ResponseEntity.status(201).body(Map.of(
                "status", "SCHEDULED",
                "bookedBy", auth.getName()
        ));
    }

    @PatchMapping("/appointments/{id}/complete")
    @PreAuthorize("hasAnyRole('DOCTOR', 'ADMIN')")
    public ResponseEntity<Map<String, String>> complete(@PathVariable String id, Authentication auth) {
        return ResponseEntity.ok(Map.of(
                "id", id,
                "status", "COMPLETED",
                "updatedBy", auth.getName()
        ));
    }

    @GetMapping("/admin/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> audit() {
        return ResponseEntity.ok(Map.of("audit", "enabled"));
    }
}
