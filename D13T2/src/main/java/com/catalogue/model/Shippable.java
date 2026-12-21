package com.catalogue.model;

import java.math.BigDecimal;

/** Capability: this product is a physical item that has to be shipped. */
public interface Shippable {
    BigDecimal weightKg();
}
