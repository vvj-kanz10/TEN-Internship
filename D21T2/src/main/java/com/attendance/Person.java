package com.attendance;

/** Shared base class. Fields are private (encapsulation). */
public abstract class Person {
    private final String id;
    private final String name;

    protected Person(String id, String name) {
        if (id == null || id.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Id and name are required");
        }
        this.id = id;
        this.name = name;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public abstract String role();
}
