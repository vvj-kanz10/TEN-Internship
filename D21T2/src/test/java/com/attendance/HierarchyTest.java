package com.attendance;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class HierarchyTest {
    private final LocalDate today = LocalDate.now();
    private final Teacher teacher = new Teacher("T1", "Anita");

    private void attend(Student student, int present, int absent) {
        for (int i = 0; i < present + absent; i++) {
            teacher.mark(student, today.minusDays(i), i < present ? Status.PRESENT : Status.ABSENT);
        }
    }

    @Test
    void sameAttendanceDifferentResultByType() {
        List<Student> students = List.of(
                new RegularStudent("S1", "Asha", 75),
                new ScholarshipStudent("S2", "Ravi", 85));
        students.forEach(s -> attend(s, 8, 2));
        assertTrue(students.get(0).isEligible());
        assertFalse(students.get(1).isEligible());
    }

    @Test
    void exactlyTheMinimumIsEligible() {
        Student student = new RegularStudent("S1", "Asha", 75);
        attend(student, 3, 1);
        assertTrue(student.isEligible());
    }

    @Test
    void noRecordsMeansNotEligible() {
        Student student = new RegularStudent("S1", "Asha", 75);
        assertEquals(0, student.percentage());
        assertFalse(student.isEligible());
    }

    @Test
    void rejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> new RegularStudent("", "Asha", 75));
        assertThrows(IllegalArgumentException.class, () -> new RegularStudent("S1", " ", 75));
        assertThrows(IllegalArgumentException.class, () -> new RegularStudent("S1", "Asha", 101));
        Student student = new RegularStudent("S1", "Asha", 75);
        assertThrows(IllegalArgumentException.class,
                () -> student.mark(new AttendanceRecord("S9", today, Status.PRESENT)));
        assertThrows(IllegalArgumentException.class,
                () -> teacher.mark(student, today.plusDays(1), Status.PRESENT));
    }

    @Test
    void rejectsDuplicateDay() {
        Student student = new RegularStudent("S1", "Asha", 75);
        teacher.mark(student, today, Status.PRESENT);
        assertThrows(IllegalStateException.class, () -> teacher.mark(student, today, Status.ABSENT));
        assertEquals(100, student.percentage());
    }

    @Test
    void handles45000Records() {
        long total = 0;
        for (int s = 0; s < 900; s++) {
            Student student = new RegularStudent("S" + s, "N" + s, 75);
            attend(student, 50, 0);
            total += student.totalDays();
        }
        assertEquals(45_000, total);
    }
}
