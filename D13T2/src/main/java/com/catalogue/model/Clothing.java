package com.catalogue.model;

import java.math.BigDecimal;

public final class Clothing extends PhysicalProduct implements Taxable, Discountable {
    public enum Size { XS, S, M, L, XL, XXL }

    private final Size size;
    private final BigDecimal discountPercent;

    public Clothing(String id, String name, BigDecimal price, int stock, BigDecimal weightKg,
                    Size size, BigDecimal discountPercent) {
        super(id, name, price, stock, weightKg);
        if (size == null) throw new IllegalArgumentException("size must not be null");
        this.size = size;
        this.discountPercent = DiscountSupport.check(discountPercent);
    }

    public Size getSize() { return size; }
    @Override public BigDecimal discountPercent() { return discountPercent; }
    @Override public String taxClass() { return "clothing"; }
    @Override public String type() { return "Clothing"; }
    @Override public String describe() { return "size " + size; }
}
