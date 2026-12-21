package com.catalogue.model;

import java.math.BigDecimal;

public final class Electronics extends PhysicalProduct implements Taxable, Discountable {
    private final int warrantyMonths;
    private final BigDecimal discountPercent;

    public Electronics(String id, String name, BigDecimal price, int stock, BigDecimal weightKg,
                       int warrantyMonths, BigDecimal discountPercent) {
        super(id, name, price, stock, weightKg);
        if (warrantyMonths < 0 || warrantyMonths > 120) throw new IllegalArgumentException("warrantyMonths must be 0-120: " + warrantyMonths);
        this.warrantyMonths = warrantyMonths;
        this.discountPercent = DiscountSupport.check(discountPercent);
    }

    public int getWarrantyMonths() { return warrantyMonths; }
    @Override public BigDecimal discountPercent() { return discountPercent; }
    @Override public String taxClass() { return "electronics"; }
    @Override public String type() { return "Electronics"; }
    @Override public String describe() { return warrantyMonths + " months warranty"; }
}
