package com.attendance;

import java.nio.file.Path;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        try {
            run(new Settings(Path.of("config", "application.properties")));
        } catch (RuntimeException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    static void run(Settings settings) {
        int count = settings.intBetween("records", 1, 1_000_000);
        int minimum = settings.intBetween("minimum.percentage", 0, 100);
        AttendanceBook book = new AttendanceBook();

        long t0 = System.nanoTime();
        for (int i = 0; i < count; i++) {
            int day = i % 100;
            int student = i / 100 + 1;
            String studentId = String.format("S%04d", student);
            LocalDate date = LocalDate.now().minusDays(100 - day);
            Status status = (student + day) % (student % 7 + 2) == 0 ? Status.ABSENT : Status.PRESENT;
            book.mark(AttendanceRecord.of(studentId, date, status));
        }
        long t1 = System.nanoTime();
        int inWeek = book.between(LocalDate.now().minusDays(7), LocalDate.now()).size();
        long t2 = System.nanoTime();
        int low = book.studentsBelow(minimum).size();
        long t3 = System.nanoTime();

        System.out.println("Records saved: " + book.size());
        System.out.println("Records in the last 7 days: " + inWeek);
        System.out.println("Students below " + minimum + "%: " + low);
        time("Save all records", t1 - t0);
        time("Date range search (7 days)", t2 - t1);
        time("Find low attendance", t3 - t2);
    }

    private static void time(String step, long nanos) {
        System.out.println("TIMING " + step + " : " + nanos / 1_000_000 + " ms");
    }
}
