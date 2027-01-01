package com.attendance;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
@Import(Seeder.class)
class RepositoryTest {
    @Autowired AttendanceRepository attendance;
    @Autowired StudentRepository students;
    @Autowired Seeder seeder;

    @Test
    void calculatesPercentageAndFindsLowStudents() {
        Student s = students.save(new Student("S0001", "Asha"));
        attendance.save(new Attendance(s, LocalDate.now(), Status.PRESENT));
        attendance.save(new Attendance(s, LocalDate.now().minusDays(1), Status.ABSENT));
        assertEquals(50.0, attendance.percentageOf("S0001"), 0.001);
        assertEquals(1, attendance.below(75).size());
        assertTrue(attendance.below(50).isEmpty());
    }

    @Test
    void unknownStudentGivesNoResult() {
        assertNull(attendance.percentageOf("S9999"));
        assertTrue(attendance.below(75).isEmpty());
    }

    @Test
    void sameDayCannotBeMarkedTwice() {
        Student s = students.save(new Student("S0001", "Asha"));
        attendance.saveAndFlush(new Attendance(s, LocalDate.now(), Status.PRESENT));
        assertThrows(DataIntegrityViolationException.class,
                () -> attendance.saveAndFlush(new Attendance(s, LocalDate.now(), Status.ABSENT)));
    }

    @Test
    void handlesFiftyFiveThousandRecords() {
        seeder.seed(55_000);
        assertEquals(55_000, attendance.count());
        assertEquals(550, students.count());
        assertEquals(55_000, attendance.countByStatus(Status.PRESENT) + attendance.countByStatus(Status.ABSENT));
        assertFalse(attendance.below(75).isEmpty());
    }
}
