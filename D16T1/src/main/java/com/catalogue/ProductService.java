package com.catalogue;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business rules live here. The database is only reached through the repository. */
@Service
@Transactional
public class ProductService {
    private final ProductRepository products;

    public ProductService(ProductRepository products) {
        this.products = products;
    }

    public Product add(String sku, String name, BigDecimal price, int stock) {
        String cleanSku = required(sku, "sku", 30);
        String cleanName = required(name, "name", 120);
        if (price == null || price.signum() <= 0) throw new IllegalArgumentException("price must be above 0");
        if (stock < 0) throw new IllegalArgumentException("stock cannot be negative");
        if (products.existsBySku(cleanSku)) throw new IllegalStateException("sku already exists: " + cleanSku);
        return products.save(new Product(cleanSku, cleanName, price, stock));
    }

    public Product find(String sku) {
        String clean = required(sku, "sku", 30);
        return products.findBySku(clean)
                .orElseThrow(() -> new NoSuchElementException("No product with sku " + clean));
    }

    public Product sell(String sku, int quantity) {
        if (quantity < 1) throw new IllegalArgumentException("quantity must be at least 1");
        Product product = find(sku);
        if (quantity > product.getStock()) throw new IllegalStateException("not enough stock");
        product.setStock(product.getStock() - quantity);
        return products.save(product);
    }

    public void delete(String sku) {
        products.delete(find(sku));
    }

    public BigDecimal totalStockValue() {
        return products.findAll().stream()
                .map(p -> p.getPrice().multiply(BigDecimal.valueOf(p.getStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static String required(String text, String field, int max) {
        if (text == null || text.isBlank()) throw new IllegalArgumentException(field + " is required");
        String clean = text.strip();
        if (clean.length() > max) throw new IllegalArgumentException(field + " is too long");
        return clean;
    }
}
