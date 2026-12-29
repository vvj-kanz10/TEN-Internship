package com.attendance;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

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
        int count = settings.positiveInt("students");
        int days = settings.positiveInt("days");
        int regular = settings.positiveInt("regular.minimum");
        int scholarship = settings.positiveInt("scholarship.minimum");
        Teacher teacher = new Teacher("T1", "Anita");
        LocalDate start = LocalDate.now().minusDays(days);

        long t0 = System.nanoTime();
        List<Student> students = new ArrayList<>();
        for (int s = 1; s <= count; s++) {
            Student student = s % 5 == 0
                    ? new ScholarshipStudent("S" + s, "Student " + s, scholarship)
                    : new RegularStudent("S" + s, "Student " + s, regular);
            for (int day = 0; day < days; day++) {
                Status status = (s + day) % (s % 7 + 2) == 0 ? Status.ABSENT : Status.PRESENT;
                teacher.mark(student, start.plusDays(day), status);
            }
            students.add(student);
        }
        long t1 = System.nanoTime();
        long shortage = students.stream().filter(s -> !s.isEligible()).count();
        long t2 = System.nanoTime();
        List<String> reports = students.stream().map(Reportable::report).toList();
        long t3 = System.nanoTime();

        long total = students.stream().mapToLong(Student::totalDays).sum();
        System.out.println("Records saved: " + total);
        reports.stream().limit(5).forEach(System.out::println);
        System.out.println("Students with shortage: " + shortage);
        System.out.println("Save all records: " + (t1 - t0) / 1_000_000 + " ms");
        System.out.println("Eligibility check: " + (t2 - t1) / 1_000_000 + " ms");
        System.out.println("Build all reports: " + (t3 - t2) / 1_000_000 + " ms");
    }
}
