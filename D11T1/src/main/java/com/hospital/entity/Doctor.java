package com.hospital.entity;

import jakarta.persistence.*;

@Entity
@Table(
    name = "doctors",
    indexes = {
        @Index(name = "idx_doctor_department", columnList = "department"),
        @Index(name = "idx_doctor_license", columnList = "licenseNumber", unique = true)
    }
)
public class Doctor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, length = 80)
    private String department;

    @Column(nullable = false, unique = true, length = 60)
    private String licenseNumber;

    protected Doctor() {}

    public Doctor(String fullName, String department, String licenseNumber) {
        this.fullName = fullName;
        this.department = department;
        this.licenseNumber = licenseNumber;
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getDepartment() { return department; }
    public String getLicenseNumber() { return licenseNumber; }
}
