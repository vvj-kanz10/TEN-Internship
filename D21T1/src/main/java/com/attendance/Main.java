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
        int students = settings.positiveInt("students");
        int days = settings.positiveInt("days");
        AttendanceRegister register = new AttendanceRegister();
        LocalDate start = LocalDate.now().minusDays(days);

        long t0 = System.nanoTime();
        for (int s = 1; s <= students; s++) {
            for (int day = 0; day < days; day++) {
                Status status = (s + day) % (s % 7 + 2) == 0 ? Status.ABSENT : Status.PRESENT;
                register.mark(new AttendanceRecord("S" + s, start.plusDays(day), status));
            }
        }
        long t1 = System.nanoTime();
        double first = register.percentage("S1");
        long t2 = System.nanoTime();
        long low = register.countBelow(75);
        long t3 = System.nanoTime();

        System.out.println("Student Attendance Portal started on Java " + Runtime.version().feature());
        System.out.println("Records saved: " + register.size());
        System.out.printf("Attendance of S1: %.1f%%%n", first);
        System.out.println("Students below 75%: " + low);
        System.out.println("Save all records: " + (t1 - t0) / 1_000_000 + " ms");
        System.out.println("One student lookup: " + (t2 - t1) / 1_000_000 + " ms");
        System.out.println("Find low attendance: " + (t3 - t2) / 1_000_000 + " ms");
    }
}
