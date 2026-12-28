package com.delivery;

import jakarta.persistence.*;

@Entity
@Table(name = "customers")
public class Customer {
    @Id @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String name;

    protected Customer() { }

    public Customer(String name) {
        if (name == null || name.isBlank() || name.length() > 60)
            throw new IllegalArgumentException("Customer name must be 1 to 60 characters");
        this.name = name.trim();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
