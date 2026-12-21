package com.catalogue.pricing;

import com.catalogue.config.AppConfig;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

/** Business rules for tax and shipping. Built from config so rates are never hard-coded in the logic. */
public final class PricingRules {
    private final Map<String, BigDecimal> taxRates;
    private final BigDecimal shippingBase;
    private final BigDecimal shippingPerKg;
    private final BigDecimal freeShippingAbove;

    public PricingRules(Map<String, BigDecimal> taxRates, BigDecimal shippingBase,
                        BigDecimal shippingPerKg, BigDecimal freeShippingAbove) {
        this.taxRates = Map.copyOf(taxRates);
        this.shippingBase = shippingBase;
        this.shippingPerKg = shippingPerKg;
        this.freeShippingAbove = freeShippingAbove;
    }

    public static PricingRules fromConfig(AppConfig c) {
        BigDecimal zero = BigDecimal.ZERO;
        BigDecimal one = BigDecimal.ONE;
        BigDecimal big = new BigDecimal("1000000");
        return new PricingRules(Map.of(
                "electronics", c.getDecimal("tax.rate.electronics", new BigDecimal("0.18"), zero, one),
                "clothing", c.getDecimal("tax.rate.clothing", new BigDecimal("0.12"), zero, one),
                "grocery", c.getDecimal("tax.rate.grocery", new BigDecimal("0.05"), zero, one),
                "digital", c.getDecimal("tax.rate.digital", new BigDecimal("0.18"), zero, one)),
                c.getDecimal("shipping.base", new BigDecimal("40.00"), zero, big),
                c.getDecimal("shipping.per.kg", new BigDecimal("25.00"), zero, big),
                c.getDecimal("shipping.free.above", new BigDecimal("1000.00"), zero, big));
    }

    public static PricingRules defaults() { return fromConfig(AppConfig.of(new java.util.Properties())); }

    public BigDecimal taxRate(String taxClass) {
        BigDecimal r = taxRates.get(taxClass);
        if (r == null) throw new IllegalArgumentException("No tax rate configured for class: " + taxClass);
        return r;
    }

    /** Flat base plus per-kg charge, free once the order subtotal reaches the free-shipping threshold. */
    public BigDecimal shipping(BigDecimal totalWeightKg, BigDecimal subtotal) {
        if (subtotal.compareTo(freeShippingAbove) >= 0) return BigDecimal.ZERO.setScale(2);
        return shippingBase.add(shippingPerKg.multiply(totalWeightKg)).setScale(2, RoundingMode.HALF_UP);
    }
}
