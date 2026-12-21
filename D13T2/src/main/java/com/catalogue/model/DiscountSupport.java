package com.catalogue.model;

import java.math.BigDecimal;

/** Shared check so every Discountable product validates its percentage the same way. */
final class DiscountSupport {
    private DiscountSupport() {}

    static BigDecimal check(BigDecimal percent) {
        if (percent == null || percent.signum() < 0 || percent.compareTo(BigDecimal.valueOf(90)) > 0) {
            throw new IllegalArgumentException("discountPercent must be between 0 and 90: " + percent);
        }
        return percent;
    }
}
