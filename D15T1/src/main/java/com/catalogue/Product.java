package com.catalogue;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products", indexes = {
        @Index(name = "idx_product_category", columnList = "category_id"),
        @Index(name = "idx_product_price", columnList = "price")
})
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String sku;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private int stock;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    protected Product() { }

    public Product(String sku, String name, BigDecimal price, int stock, Category category) {
        this.sku = Checks.text(sku, "sku", 30);
        this.name = Checks.text(name, "name", 120);
        if (price == null || price.signum() <= 0 || price.compareTo(new BigDecimal("10000000")) >= 0) {
            throw new IllegalArgumentException("price must be above 0 and below 10000000");
        }
        if (stock < 0) throw new IllegalArgumentException("stock cannot be negative");
        if (category == null) throw new IllegalArgumentException("category is required");
        this.price = price;
        this.stock = stock;
        this.category = category;
    }

    public Long getId() { return id; }
    public String getSku() { return sku; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public int getStock() { return stock; }
    public Category getCategory() { return category; }
}
