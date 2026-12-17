package org.example;

public class Patient extends Person {
    private final int age;

    public Patient(String name, int age) {
        super(name);
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Age must be between 0 and 120");
        }
        this.age = age;
    }

    public int getAge() {
        return age;
    }

    @Override
    public String describe() {
        return "Patient " + getName() + ", age " + age;
    }
}
