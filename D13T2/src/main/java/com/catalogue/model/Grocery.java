package com.catalogue.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Taxable and shippable, but never discounted. */
public final class Grocery extends PhysicalProduct implements Taxable {
    private final LocalDate expiryDate;

    public Grocery(String id, String name, BigDecimal price, int stock, BigDecimal weightKg, LocalDate expiryDate) {
        super(id, name, price, stock, weightKg);
        if (expiryDate == null) throw new IllegalArgumentException("expiryDate must not be null");
        this.expiryDate = expiryDate;
    }

    public LocalDate getExpiryDate() { return expiryDate; }

    /** A product expiring today is still fine; it is expired from the next day. */
    public boolean isExpired(LocalDate today) { return expiryDate.isBefore(today); }

    @Override public String taxClass() { return "grocery"; }
    @Override public String type() { return "Grocery"; }
    @Override public String describe() { return "expires " + expiryDate; }
}
