package com.catalogue;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/** Every exception from every controller ends up here. */
@ControllerAdvice
@ResponseBody
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ApiError> notFound(ProductNotFoundException e, HttpServletRequest req) {
        return reply(HttpStatus.NOT_FOUND, e.getMessage(), req, Map.of());
    }

    @ExceptionHandler(DuplicateProductException.class)
    public ResponseEntity<ApiError> duplicate(DuplicateProductException e, HttpServletRequest req) {
        return reply(HttpStatus.CONFLICT, e.getMessage(), req, Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> invalid(MethodArgumentNotValidException e, HttpServletRequest req) {
        Map<String, String> fields = new TreeMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> fields.put(f.getField(), f.getDefaultMessage()));
        return reply(HttpStatus.BAD_REQUEST, "Validation failed", req, fields);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> badJson(HttpMessageNotReadableException e, HttpServletRequest req) {
        return reply(HttpStatus.BAD_REQUEST, "Request body is missing or not valid JSON", req, Map.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> wrongType(MethodArgumentTypeMismatchException e, HttpServletRequest req) {
        return reply(HttpStatus.BAD_REQUEST, "Wrong type for parameter " + e.getName(), req, Map.of());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> badInput(IllegalArgumentException e, HttpServletRequest req) {
        return reply(HttpStatus.BAD_REQUEST, e.getMessage(), req, Map.of());
    }

    /** Everything else: Spring's own 404/405/415 keep their status, real bugs become a safe 500. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> other(Exception e, HttpServletRequest req) {
        if (e instanceof ErrorResponse known) {
            HttpStatus status = HttpStatus.valueOf(known.getStatusCode().value());
            return reply(status, status.getReasonPhrase(), req, Map.of());
        }
        String traceId = UUID.randomUUID().toString();
        log.error("Unhandled error traceId={} path={}", traceId, clean(req.getRequestURI()), e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong", req, Map.of(), traceId);
    }

    private ResponseEntity<ApiError> reply(HttpStatus status, String message,
                                           HttpServletRequest req, Map<String, String> fields) {
        String traceId = UUID.randomUUID().toString();
        log.warn("{} {} {} traceId={} message={}", status.value(), req.getMethod(),
                clean(req.getRequestURI()), traceId, clean(message));
        return build(status, message, req, fields, traceId);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String message, HttpServletRequest req,
                                           Map<String, String> fields, String traceId) {
        return ResponseEntity.status(status).body(new ApiError(Instant.now(), status.value(),
                status.getReasonPhrase(), message, req.getRequestURI(), traceId, fields));
    }

    /** Stops user input from faking extra log lines. */
    private static String clean(String text) {
        return text == null ? "" : text.replaceAll("[\\r\\n\\t]", "_");
    }
}
