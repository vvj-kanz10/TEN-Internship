package com.attendance;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students/{id}/attendance")
public class AttendanceController {
    public record Mark(@NotNull @PastOrPresent LocalDate date, @NotNull Status status) { }

    private final AttendanceService service;

    public AttendanceController(AttendanceService service) {
        this.service = service;
    }

    @GetMapping
    public List<AttendanceRecord> list(@PathVariable String id) {
        return service.of(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AttendanceRecord mark(@PathVariable String id, @Valid @RequestBody Mark body) {
        return service.mark(id, body.date(), body.status());
    }
}
