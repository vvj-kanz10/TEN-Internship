package com.hospital.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(
    name = "patients",
    indexes = {
        @Index(name = "idx_patient_email", columnList = "email", unique = true)
    }
)
public class Patient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(length = 25)
    private String phone;

    private LocalDate dateOfBirth;

    protected Patient() {}

    public Patient(String fullName, String email, String phone, LocalDate dateOfBirth) {
        this.fullName = fullName;
        this.email = email.toLowerCase().trim();
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
}
