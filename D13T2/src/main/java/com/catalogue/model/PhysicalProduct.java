package com.catalogue.model;

import java.math.BigDecimal;

/** Inheritance level 2: anything with weight that must be shipped. */
public abstract class PhysicalProduct extends Product implements Shippable {
    private static final BigDecimal MAX_WEIGHT = new BigDecimal("1000");
    private final BigDecimal weightKg;

    protected PhysicalProduct(String id, String name, BigDecimal price, int stock, BigDecimal weightKg) {
        super(id, name, price, stock);
        if (weightKg == null || weightKg.signum() <= 0 || weightKg.compareTo(MAX_WEIGHT) > 0) {
            throw new IllegalArgumentException("weightKg must be above 0 and at most 1000: " + weightKg);
        }
        this.weightKg = weightKg;
    }

    @Override
    public final BigDecimal weightKg() { return weightKg; }
}
