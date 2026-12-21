package com.catalogue.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Base of the product hierarchy.
 * Encapsulation: all fields are private; stock can only change through {@link #removeStock} / {@link #addStock}.
 * Polymorphism: subclasses supply {@link #type()} and {@link #describe()}.
 */
public abstract class Product {
    private final String id;
    private final String name;
    private final BigDecimal price;
    private int stock;

    protected Product(String id, String name, BigDecimal price, int stock) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        Objects.requireNonNull(price, "price must not be null");
        if (price.signum() < 0) throw new IllegalArgumentException("price must not be negative: " + price);
        if (stock < 0) throw new IllegalArgumentException("stock must not be negative: " + stock);
        this.price = price.setScale(2, RoundingMode.HALF_UP);
        this.stock = stock;
    }

    protected static String requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException(field + " must not be null or blank");
        return value.trim();
    }

    /** Short label such as "Electronics". Also used as the category. */
    public abstract String type();

    /** One line of type-specific detail. */
    public abstract String describe();

    public final String getId() { return id; }
    public final String getName() { return name; }
    public final String getCategory() { return type(); }
    public final BigDecimal getPrice() { return price; }
    public final int getStock() { return stock; }

    public final BigDecimal stockValue() { return price.multiply(BigDecimal.valueOf(stock)); }

    public final void removeStock(int qty) {
        if (qty < 1) throw new IllegalArgumentException("quantity must be at least 1: " + qty);
        if (qty > stock) {
            throw new InsufficientStockException("Only " + stock + " of '" + name + "' (" + id + ") in stock, requested " + qty);
        }
        stock -= qty;
    }

    public final void addStock(int qty) {
        if (qty < 1) throw new IllegalArgumentException("quantity must be at least 1: " + qty);
        if ((long) stock + qty > Integer.MAX_VALUE) throw new IllegalArgumentException("stock would overflow");
        stock += qty;
    }

    @Override
    public final boolean equals(Object o) { return o instanceof Product p && id.equals(p.id); }

    @Override
    public final int hashCode() { return id.hashCode(); }

    @Override
    public String toString() {
        return String.format("%s[%s | %s | %s | stock=%d | %s]", type(), id, name, price, stock, describe());
    }
}
