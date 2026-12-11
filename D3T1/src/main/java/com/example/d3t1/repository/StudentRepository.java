package com.example.d3t1.repository;

import com.example.d3t1.entity.Student;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByEmail(String email);

    // Custom JPQL: note it uses the entity name (Student) and field names, not table/column names
    @Query("SELECT s FROM Student s WHERE LOWER(s.department) = LOWER(:department) ORDER BY s.name")
    List<Student> findByDepartmentIgnoreCaseSorted(@Param("department") String department);

    @Query("SELECT s FROM Student s WHERE s.cgpa >= :minCgpa ORDER BY s.cgpa DESC")
    List<Student> findTopStudents(@Param("minCgpa") double minCgpa);

    @Query("SELECT s FROM Student s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) ORDER BY s.name")
    List<Student> searchByName(@Param("keyword") String keyword);

    @Query("SELECT AVG(s.cgpa) FROM Student s WHERE LOWER(s.department) = LOWER(:department)")
    Double averageCgpaByDepartment(@Param("department") String department);
}
