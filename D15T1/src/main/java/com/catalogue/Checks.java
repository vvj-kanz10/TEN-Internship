package com.catalogue;

final class Checks {
    private Checks() { }

    static String text(String value, String field, int max) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " is required");
        String clean = value.strip();
        if (clean.length() > max) throw new IllegalArgumentException(field + " is longer than " + max);
        return clean;
    }
}
