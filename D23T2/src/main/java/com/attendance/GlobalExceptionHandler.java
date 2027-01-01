package com.attendance;

import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {
    public record ApiError(int status, String error, String message, String errorId) { }

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(StudentNotFoundException.class)
    ResponseEntity<ApiError> notFound(StudentNotFoundException e) {
        return reply(HttpStatus.NOT_FOUND, e.getMessage(), e);
    }

    @ExceptionHandler(AlreadyMarkedException.class)
    ResponseEntity<ApiError> conflict(AlreadyMarkedException e) {
        return reply(HttpStatus.CONFLICT, e.getMessage(), e);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> invalid(MethodArgumentNotValidException e) {
        String fields = String.join(", ", e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " " + f.getDefaultMessage()).sorted().toList());
        return reply(HttpStatus.BAD_REQUEST, fields, e);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiError> unreadable(HttpMessageNotReadableException e) {
        return reply(HttpStatus.BAD_REQUEST, "Request body is missing or not valid JSON", e);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<ApiError> method(HttpRequestMethodNotSupportedException e) {
        return reply(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed", e);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<ApiError> mediaType(HttpMediaTypeNotSupportedException e) {
        return reply(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Send application/json", e);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ApiError> noRoute(NoResourceFoundException e) {
        return reply(HttpStatus.NOT_FOUND, "No such URL", e);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiError> unexpected(Exception e) {
        return reply(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong", e);
    }

    private ResponseEntity<ApiError> reply(HttpStatus status, String message, Exception e) {
        String errorId = UUID.randomUUID().toString();
        if (status.is5xxServerError()) {
            log.error("errorId={} status={}", errorId, status.value(), e);
        } else {
            log.warn("errorId={} status={} type={}", errorId, status.value(), e.getClass().getSimpleName());
        }
        return ResponseEntity.status(status)
                .body(new ApiError(status.value(), status.getReasonPhrase(), message, errorId));
    }
}
