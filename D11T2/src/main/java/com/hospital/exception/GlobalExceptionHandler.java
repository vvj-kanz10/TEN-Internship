package com.hospital.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(AppointmentNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(AppointmentNotFoundException ex, HttpServletRequest req) {
        String traceId = ensureTraceId();
        log.warn("Resource not found [traceId={} path={}]: {}", traceId, req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.NOT_FOUND, "APPOINTMENT_NOT_FOUND", ex.getMessage(), req, traceId, Map.of());
    }

    @ExceptionHandler(SlotAlreadyBookedException.class)
    public ResponseEntity<ApiErrorResponse> handleConflict(SlotAlreadyBookedException ex, HttpServletRequest req) {
        String traceId = ensureTraceId();
        log.warn("Booking conflict [traceId={} path={}]: {}", traceId, req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.CONFLICT, "SLOT_ALREADY_BOOKED", ex.getMessage(), req, traceId, Map.of());
    }

    @ExceptionHandler(InvalidAppointmentException.class)
    public ResponseEntity<ApiErrorResponse> handleInvalid(InvalidAppointmentException ex, HttpServletRequest req) {
        String traceId = ensureTraceId();
        log.warn("Invalid appointment request [traceId={} path={}]: {}", traceId, req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, "INVALID_APPOINTMENT", ex.getMessage(), req, traceId, Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        String traceId = ensureTraceId();
        Map<String, String> fields = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(err -> fields.put(err.getField(), err.getDefaultMessage()));
        log.warn("Validation failed [traceId={} path={} fields={}]", traceId, req.getRequestURI(), fields.keySet());
        return build(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Request validation failed", req, traceId, fields);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraint(ConstraintViolationException ex, HttpServletRequest req) {
        String traceId = ensureTraceId();
        log.warn("Constraint violation [traceId={} path={}]: {}", traceId, req.getRequestURI(), ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, "CONSTRAINT_VIOLATION", "Invalid request parameter", req, traceId, Map.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest req) {
        String traceId = ensureTraceId();
        log.warn("Malformed JSON [traceId={} path={}]", traceId, req.getRequestURI());
        return build(HttpStatus.BAD_REQUEST, "MALFORMED_JSON", "Request body could not be parsed", req, traceId, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnexpected(Exception ex, HttpServletRequest req) {
        String traceId = ensureTraceId();
        log.error("Unhandled server error [traceId={} path={}]", traceId, req.getRequestURI(), ex);
        // Never leak internal stack traces or exception class names to clients
        return build(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_ERROR",
                "An unexpected error occurred. Reference traceId=" + traceId,
                req,
                traceId,
                Map.of()
        );
    }

    private ResponseEntity<ApiErrorResponse> build(
            HttpStatus status,
            String code,
            String message,
            HttpServletRequest req,
            String traceId,
            Map<String, String> fieldErrors
    ) {
        ApiErrorResponse body = new ApiErrorResponse(
                Instant.now(),
                status.value(),
                code,
                message,
                req.getRequestURI(),
                traceId,
                fieldErrors
        );
        return ResponseEntity.status(status).body(body);
    }

    private String ensureTraceId() {
        String current = MDC.get("traceId");
        return (current == null || current.isBlank()) ? UUID.randomUUID().toString() : current;
    }
}
