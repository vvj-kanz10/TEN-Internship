package com.attendance;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {
    public record Mark(
            @NotNull @Pattern(regexp = "S\\d{4,6}") String studentId,
            @NotNull @PastOrPresent LocalDate date,
            @NotNull Status status) { }

    private static final Logger log = LoggerFactory.getLogger(AttendanceController.class);
    private final Map<String, Map<LocalDate, AttendanceRecord>> data = new ConcurrentHashMap<>();

    public AttendanceController(@Value("${attendance.seed.count:60000}") int count) {
        if (count < 0 || count > 1_000_000) {
            throw new IllegalArgumentException("attendance.seed.count must be 0 to 1000000");
        }
        long start = System.nanoTime();
        for (int i = 0; i < count; i++) {
            int day = i % 100;
            int student = i / 100 + 1;
            String studentId = String.format("S%04d", student);
            LocalDate date = LocalDate.now().minusDays(100 - day);
            Status status = (student + day) % (student % 7 + 2) == 0 ? Status.ABSENT : Status.PRESENT;
            add(AttendanceRecord.of(studentId, date, status));
        }
        log.info("TIMING Seed {} records : {} ms", count, (System.nanoTime() - start) / 1_000_000);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AttendanceRecord mark(@Valid @RequestBody Mark body) {
        AttendanceRecord record = AttendanceRecord.of(body.studentId(), body.date(), body.status());
        if (!add(record)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "already marked");
        }
        return record;
    }

    /** The id comes from the token, so a student cannot ask for someone else's records. */
    @GetMapping("/me")
    public List<AttendanceRecord> mine(Authentication user) {
        return list(user.getName());
    }

    @GetMapping("/{studentId}")
    public List<AttendanceRecord> of(@PathVariable String studentId) {
        return list(studentId);
    }

    private List<AttendanceRecord> list(String studentId) {
        return data.getOrDefault(studentId, Map.of()).values().stream()
                .sorted(Comparator.comparing(AttendanceRecord::date)).toList();
    }

    private boolean add(AttendanceRecord r) {
        return data.computeIfAbsent(r.studentId(), k -> new ConcurrentHashMap<>())
                .putIfAbsent(r.date(), r) == null;
    }
}
