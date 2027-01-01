package com.attendance;

import jakarta.persistence.*;
import java.time.LocalDate;

/** The unique constraint stops the same student being marked twice on one day. */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "class_date"}))
public class Attendance {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;

    @Column(name = "class_date", nullable = false)
    private LocalDate day;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    protected Attendance() { }

    public Attendance(Student student, LocalDate day, Status status) {
        this.student = student;
        this.day = day;
        this.status = status;
    }

    public Student getStudent() { return student; }
    public LocalDate getDay() { return day; }
    public Status getStatus() { return status; }
}
