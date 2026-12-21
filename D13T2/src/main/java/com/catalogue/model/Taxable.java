package com.catalogue.model;

/** Capability: this product is taxed. The tax class is looked up in the pricing rules (from config). */
public interface Taxable {
    String taxClass();
}
