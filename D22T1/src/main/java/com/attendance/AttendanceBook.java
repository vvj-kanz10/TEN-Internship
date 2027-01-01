package com.attendance;

import java.time.LocalDate;
import java.util.*;

/** Attendance rules on top of the repository, with two indexes for fast searches. */
public class AttendanceBook {
    private static final Comparator<AttendanceRecord> BY_DATE_THEN_STUDENT =
            Comparator.comparing(AttendanceRecord::date).thenComparing(AttendanceRecord::studentId);

    private final Repository<String, AttendanceRecord> records = new InMemoryRepository<>(AttendanceRecord::id);
    private final Map<String, Set<String>> byStudent = new HashMap<>();
    private final NavigableMap<LocalDate, Set<String>> byDate = new TreeMap<>();

    public void mark(AttendanceRecord r) {
        records.add(r);
        byStudent.computeIfAbsent(r.studentId(), k -> new HashSet<>()).add(r.id());
        byDate.computeIfAbsent(r.date(), k -> new HashSet<>()).add(r.id());
    }

    public boolean remove(String id) {
        Optional<AttendanceRecord> found = records.findById(id);
        found.ifPresent(r -> {
            records.delete(id);
            byStudent.get(r.studentId()).remove(id);
            byDate.get(r.date()).remove(id);
        });
        return found.isPresent();
    }

    public List<AttendanceRecord> between(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("'from' must not be after 'to'");
        }
        return byDate.subMap(from, true, to, true).values().stream()
                .flatMap(Set::stream)
                .map(id -> records.findById(id).orElseThrow())
                .sorted(BY_DATE_THEN_STUDENT)
                .toList();
    }

    public double percentage(String studentId) {
        Set<String> ids = byStudent.getOrDefault(studentId, Set.of());
        if (ids.isEmpty()) {
            throw new IllegalArgumentException("No records for student: " + studentId);
        }
        long present = ids.stream()
                .filter(id -> records.findById(id).orElseThrow().status() == Status.PRESENT)
                .count();
        return present * 100.0 / ids.size();
    }

    public List<String> studentsBelow(double minimum) {
        return byStudent.entrySet().stream()
                .filter(e -> !e.getValue().isEmpty())
                .map(Map.Entry::getKey)
                .filter(s -> percentage(s) < minimum)
                .sorted()
                .toList();
    }

    public int size() {
        return records.size();
    }
}
