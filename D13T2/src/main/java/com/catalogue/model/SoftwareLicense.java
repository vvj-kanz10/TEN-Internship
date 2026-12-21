package com.catalogue.model;

import java.math.BigDecimal;

/** Digital, taxable, never discounted. */
public final class SoftwareLicense extends DigitalProduct {
    private final int licenseYears;

    public SoftwareLicense(String id, String name, BigDecimal price, int stock, int downloadSizeMb, int licenseYears) {
        super(id, name, price, stock, downloadSizeMb);
        if (licenseYears < 1 || licenseYears > 50) throw new IllegalArgumentException("licenseYears must be 1-50: " + licenseYears);
        this.licenseYears = licenseYears;
    }

    public int getLicenseYears() { return licenseYears; }
    @Override public String type() { return "Software"; }
    @Override public String describe() { return licenseYears + " year license"; }
}
