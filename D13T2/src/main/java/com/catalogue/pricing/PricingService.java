package com.catalogue.pricing;

import com.catalogue.model.Discountable;
import com.catalogue.model.Product;
import com.catalogue.model.Shippable;
import com.catalogue.model.Taxable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Business logic. It never asks "what class are you?". It asks "can you be discounted / taxed / shipped?"
 * so a new product type with the right interfaces needs no change here.
 */
public final class PricingService {
    private final PricingRules rules;

    public PricingService(PricingRules rules) { this.rules = rules; }

    public PriceBreakdown quote(Product p, int quantity) {
        if (p == null) throw new IllegalArgumentException("product must not be null");
        if (quantity < 1) throw new IllegalArgumentException("quantity must be at least 1: " + quantity);

        BigDecimal unit = p.getPrice();
        BigDecimal discountPerUnit = BigDecimal.ZERO;
        if (p instanceof Discountable d) discountPerUnit = d.discountAmount(unit);
        BigDecimal afterDiscount = unit.subtract(discountPerUnit);

        BigDecimal taxPerUnit = BigDecimal.ZERO;
        if (p instanceof Taxable t) {
            taxPerUnit = afterDiscount.multiply(rules.taxRate(t.taxClass())).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal qty = BigDecimal.valueOf(quantity);
        BigDecimal subtotal = afterDiscount.add(taxPerUnit).multiply(qty);

        BigDecimal shipping = BigDecimal.ZERO.setScale(2);
        if (p instanceof Shippable s) shipping = rules.shipping(s.weightKg().multiply(qty), subtotal);

        return new PriceBreakdown(quantity, unit,
                discountPerUnit.multiply(qty), taxPerUnit.multiply(qty), shipping, subtotal.add(shipping));
    }
}
