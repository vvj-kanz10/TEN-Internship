package com.attendance;

import jakarta.persistence.*;

@Entity
public class Student {
    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    protected Student() { }

    public Student(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
}
