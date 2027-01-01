package com.attendance;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    long countByStatus(Status status);

    /** Empty result (null) means the student has no records. */
    @Query("""
            select 100.0 * sum(case when a.status = com.attendance.Status.PRESENT then 1 else 0 end) / count(a)
            from Attendance a where a.student.id = :studentId
            """)
    Double percentageOf(@Param("studentId") String studentId);

    @Query("""
            select new com.attendance.StudentPercentage(a.student.id,
                100.0 * sum(case when a.status = com.attendance.Status.PRESENT then 1 else 0 end) / count(a))
            from Attendance a
            group by a.student.id
            having 100.0 * sum(case when a.status = com.attendance.Status.PRESENT then 1 else 0 end) / count(a) < :minimum
            order by a.student.id
            """)
    List<StudentPercentage> below(@Param("minimum") double minimum);
}
