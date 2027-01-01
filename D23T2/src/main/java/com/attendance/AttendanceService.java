package com.attendance;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AttendanceService {
    private static final Logger log = LoggerFactory.getLogger(AttendanceService.class);
    private final Map<String, Map<LocalDate, AttendanceRecord>> data = new ConcurrentHashMap<>();

    public AttendanceService(@Value("${attendance.seed.count:55000}") int count) {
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
            data.computeIfAbsent(studentId, k -> new ConcurrentHashMap<>())
                    .put(date, AttendanceRecord.of(studentId, date, status));
        }
        log.info("TIMING Seed {} records : {} ms", count, (System.nanoTime() - start) / 1_000_000);
    }

    public List<AttendanceRecord> of(String studentId) {
        Map<LocalDate, AttendanceRecord> days = data.get(studentId);
        if (days == null) {
            throw new StudentNotFoundException(studentId);
        }
        return days.values().stream().sorted(Comparator.comparing(AttendanceRecord::date)).toList();
    }

    public AttendanceRecord mark(String studentId, LocalDate date, Status status) {
        Map<LocalDate, AttendanceRecord> days = data.get(studentId);
        if (days == null) {
            throw new StudentNotFoundException(studentId);
        }
        AttendanceRecord record = AttendanceRecord.of(studentId, date, status);
        if (days.putIfAbsent(date, record) != null) {
            throw new AlreadyMarkedException(record.id());
        }
        return record;
    }
}
