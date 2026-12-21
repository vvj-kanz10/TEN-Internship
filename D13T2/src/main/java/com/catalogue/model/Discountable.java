package com.catalogue.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Capability: this product can carry a percentage discount. */
public interface Discountable {
    /** Discount as a percentage, 0 to 90. */
    BigDecimal discountPercent();

    default BigDecimal discountAmount(BigDecimal unitPrice) {
        return unitPrice.multiply(discountPercent()).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
