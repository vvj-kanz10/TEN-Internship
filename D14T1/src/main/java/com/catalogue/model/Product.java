package com.catalogue.model;

import com.catalogue.repo.Identifiable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Immutable catalogue item. Basic invariants are enforced in the constructor. */
public final class Product implements Identifiable<String> {
    private final String id;
    private final String name;
    private final String category;
    private final BigDecimal price;
    private final int stock;

    public Product(String id, String name, String category, BigDecimal price, int stock) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        this.category = requireText(category, "category");
        Objects.requireNonNull(price, "price must not be null");
        if (price.signum() < 0) {
            throw new IllegalArgumentException("price must not be negative: " + price);
        }
        if (stock < 0) {
            throw new IllegalArgumentException("stock must not be negative: " + stock);
        }
        this.price = price.setScale(2, RoundingMode.HALF_UP);
        this.stock = stock;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be null or blank");
        }
        return value.trim();
    }

    @Override
    public String getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public BigDecimal getPrice() { return price; }
    public int getStock() { return stock; }

    /** Total value of stock on hand for this product. */
    public BigDecimal stockValue() {
        return price.multiply(BigDecimal.valueOf(stock));
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Product p && id.equals(p.id);
    }

    @Override
    public int hashCode() { return id.hashCode(); }

    @Override
    public String toString() {
        return String.format("Product[%s | %s | %s | %s | stock=%d]", id, name, category, price, stock);
    }
}
