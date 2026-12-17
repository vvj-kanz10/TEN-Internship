package org.example;

public abstract class Person {
    private final String name;

    protected Person(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    public abstract String describe();
}
