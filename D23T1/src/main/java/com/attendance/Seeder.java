package com.attendance;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Creates demo data: 100 school days per student. */
@Component
public class Seeder {
    @PersistenceContext
    private EntityManager em;

    @Transactional
    public void seed(int count) {
        if (count < 0 || count > 1_000_000) {
            throw new IllegalArgumentException("attendance.seed.count must be 0 to 1000000");
        }
        Student current = null;
        for (int i = 0; i < count; i++) {
            int day = i % 100;
            int student = i / 100 + 1;
            String studentId = String.format("S%04d", student);
            LocalDate date = LocalDate.now().minusDays(100 - day);
            Status status = (student + day) % (student % 7 + 2) == 0 ? Status.ABSENT : Status.PRESENT;
            if (day == 0) {
                em.flush();
                em.clear();
                current = new Student(studentId, "Student " + student);
                em.persist(current);
            }
            em.persist(new Attendance(current, date, status));
        }
    }
}
