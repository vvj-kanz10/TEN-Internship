package com.catalogue;

import jakarta.persistence.*;

@Entity
@Table(name = "categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String name;

    protected Category() { }

    public Category(String name) {
        this.name = Checks.text(name, "category name", 60);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
