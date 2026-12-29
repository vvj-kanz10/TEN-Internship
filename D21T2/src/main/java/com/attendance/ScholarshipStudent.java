package com.attendance;

public class ScholarshipStudent extends Student {
    private final double minimum;

    public ScholarshipStudent(String id, String name, double minimum) {
        super(id, name);
        if (minimum <= 0 || minimum > 100) {
            throw new IllegalArgumentException("Minimum must be between 0 and 100");
        }
        this.minimum = minimum;
    }

    @Override
    public double minimumPercentage() {
        return minimum;
    }

    @Override
    public String role() {
        return "Scholarship";
    }
}
