package org.example;

public class Specialist extends Doctor {
    private final String field;

    public Specialist(String name, String field) {
        super(name);
        if (field == null || field.isBlank()) {
            throw new IllegalArgumentException("Speciality is required");
        }
        this.field = field.trim();
    }

    @Override
    public int consultationFee() {
        return BASE_FEE * 2;
    }

    @Override
    public String describe() {
        return "Dr. " + getName() + " (" + field + ")";
    }
}
