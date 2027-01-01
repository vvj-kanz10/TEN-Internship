package com.attendance;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AttendanceService {
    public record Page(List<AttendanceRecord> items, long total, int page, int size) { }

    public record Summary(String studentId, long total, long present, double percentage) { }

    private static final Logger log = LoggerFactory.getLogger(AttendanceService.class);
    // student id -> (date -> record)
    private final Map<String, Map<LocalDate, AttendanceRecord>> data = new ConcurrentSkipListMap<>();

    public AttendanceService(@Value("${attendance.seed.count:50000}") int count) {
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

    public boolean add(AttendanceRecord r) {
        return data.computeIfAbsent(r.studentId(), k -> new ConcurrentHashMap<>())
                .putIfAbsent(r.date(), r) == null;
    }

    public Page search(String studentId, Status status, LocalDate from, LocalDate to, int page, int size) {
        Stream<Map<LocalDate, AttendanceRecord>> source = studentId == null
                ? data.values().stream()
                : Stream.of(data.getOrDefault(studentId, Map.of()));
        List<AttendanceRecord> matches = source.flatMap(days -> days.values().stream())
                .filter(r -> status == null || r.status() == status)
                .filter(r -> from == null || !r.date().isBefore(from))
                .filter(r -> to == null || !r.date().isAfter(to))
                .sorted(Comparator.comparing(AttendanceRecord::date).thenComparing(AttendanceRecord::studentId))
                .toList();
        List<AttendanceRecord> items = matches.stream().skip((long) page * size).limit(size).toList();
        return new Page(items, matches.size(), page, size);
    }

    public Optional<Summary> summary(String studentId) {
        Map<LocalDate, AttendanceRecord> days = data.get(studentId);
        if (days == null) {
            return Optional.empty();
        }
        long present = days.values().stream().filter(r -> r.status() == Status.PRESENT).count();
        return Optional.of(new Summary(studentId, days.size(), present, present * 100.0 / days.size()));
    }
}
