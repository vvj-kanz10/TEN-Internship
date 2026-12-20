package com.hospital.dto;

import com.hospital.model.AppointmentStatus;

import java.time.LocalDateTime;

public record AppointmentResponse(
        String id,
        String patientName,
        String patientEmail,
        String doctorName,
        String department,
        LocalDateTime appointmentTime,
        AppointmentStatus status,
        String reason
) {}
