package com.catalogue.pricing;

import java.math.BigDecimal;

/** Everything that makes up the price of one order line. All amounts are for the whole quantity. */
public record PriceBreakdown(int quantity, BigDecimal unitPrice, BigDecimal discount,
                             BigDecimal tax, BigDecimal shipping, BigDecimal total) {
    @Override
    public String toString() {
        return String.format("qty=%d unit=%s discount=%s tax=%s shipping=%s total=%s",
                quantity, unitPrice, discount, tax, shipping, total);
    }
}
