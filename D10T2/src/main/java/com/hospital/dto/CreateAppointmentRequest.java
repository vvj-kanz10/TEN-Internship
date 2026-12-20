package com.hospital.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateAppointmentRequest(
        @NotBlank(message = "patientName is required")
        @Size(min = 2, max = 100, message = "patientName must be 2-100 characters")
        String patientName,

        @NotBlank(message = "patientEmail is required")
        @Email(message = "patientEmail must be valid")
        String patientEmail,

        @NotBlank(message = "doctorName is required")
        @Size(min = 2, max = 100, message = "doctorName must be 2-100 characters")
        String doctorName,

        @NotBlank(message = "department is required")
        String department,

        @NotNull(message = "appointmentTime is required")
        @Future(message = "appointmentTime must be in the future")
        LocalDateTime appointmentTime,

        @Size(max = 300, message = "reason must be at most 300 characters")
        String reason
) {}
