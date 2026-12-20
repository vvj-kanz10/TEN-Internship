package com.hospital.repository;

import com.hospital.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    @Query("SELECT d FROM Doctor d WHERE LOWER(d.department) = LOWER(:department) ORDER BY d.fullName ASC")
    List<Doctor> findByDepartmentOrdered(@Param("department") String department);
}
