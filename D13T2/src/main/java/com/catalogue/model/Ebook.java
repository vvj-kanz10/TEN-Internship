package com.catalogue.model;

import java.math.BigDecimal;

public final class Ebook extends DigitalProduct implements Discountable {
    private final int pages;
    private final BigDecimal discountPercent;

    public Ebook(String id, String name, BigDecimal price, int stock, int downloadSizeMb, int pages, BigDecimal discountPercent) {
        super(id, name, price, stock, downloadSizeMb);
        if (pages < 1 || pages > 10_000) throw new IllegalArgumentException("pages must be 1-10000: " + pages);
        this.pages = pages;
        this.discountPercent = DiscountSupport.check(discountPercent);
    }

    public int getPages() { return pages; }
    @Override public BigDecimal discountPercent() { return discountPercent; }
    @Override public String type() { return "Ebook"; }
    @Override public String describe() { return pages + " pages, " + getDownloadSizeMb() + " MB"; }
}
