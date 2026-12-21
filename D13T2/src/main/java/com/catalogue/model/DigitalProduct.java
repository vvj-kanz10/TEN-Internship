package com.catalogue.model;

import java.math.BigDecimal;

/** Inheritance level 2: downloadable items. No weight, no shipping. */
public abstract class DigitalProduct extends Product implements Taxable {
    private final int downloadSizeMb;

    protected DigitalProduct(String id, String name, BigDecimal price, int stock, int downloadSizeMb) {
        super(id, name, price, stock);
        if (downloadSizeMb < 1 || downloadSizeMb > 100_000) {
            throw new IllegalArgumentException("downloadSizeMb must be 1-100000: " + downloadSizeMb);
        }
        this.downloadSizeMb = downloadSizeMb;
    }

    public final int getDownloadSizeMb() { return downloadSizeMb; }
    @Override public final String taxClass() { return "digital"; }
}
