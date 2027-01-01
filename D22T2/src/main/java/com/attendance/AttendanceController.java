package com.attendance;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Validated
@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {
    public record NewRecord(
            @NotNull @Pattern(regexp = "S\\d{4,6}") String studentId,
            @NotNull @PastOrPresent LocalDate date,
            @NotNull Status status) { }

    private final AttendanceService service;

    public AttendanceController(AttendanceService service) {
        this.service = service;
    }

    @GetMapping
    public AttendanceService.Page search(
            @RequestParam(required = false) @Pattern(regexp = "S\\d{4,6}") String studentId,
            @RequestParam(required = false) Status status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'from' must not be after 'to'");
        }
        return service.search(studentId, status, from, to, page, size);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AttendanceRecord mark(@Valid @RequestBody NewRecord body) {
        AttendanceRecord record = AttendanceRecord.of(body.studentId(), body.date(), body.status());
        if (!service.add(record)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "already marked");
        }
        return record;
    }

    @GetMapping("/summary/{studentId}")
    public AttendanceService.Summary summary(@PathVariable String studentId) {
        return service.summary(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "no such student"));
    }
}
