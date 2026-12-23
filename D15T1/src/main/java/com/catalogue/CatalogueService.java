package com.catalogue;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Checks input, then talks to the database. */
@Service
@Transactional(readOnly = true)
public class CatalogueService {
    private final ProductRepository products;

    public CatalogueService(ProductRepository products) {
        this.products = products;
    }

    public Product bySku(String sku) {
        String clean = Checks.text(sku, "sku", 30);
        return products.findBySku(clean)
                .orElseThrow(() -> new NoSuchElementException("No product with sku " + clean));
    }

    public Page<Product> byCategory(String category, int page, int size) {
        return products.findByCategory(Checks.text(category, "category", 60), pageOf(page, size));
    }

    public Page<Product> search(String text, int page, int size) {
        String clean = Checks.text(text, "search text", 120)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return products.searchByName(clean, pageOf(page, size));
    }

    public Page<Product> priceRange(BigDecimal min, BigDecimal max, int page, int size) {
        if (min == null || max == null || min.signum() < 0 || min.compareTo(max) > 0) {
            throw new IllegalArgumentException("need 0 <= min <= max");
        }
        return products.findInPriceRange(min, max, pageOf(page, size));
    }

    public List<CategoryStats> stats() {
        return products.statsPerCategory();
    }

    @Transactional
    public int restock(int threshold, int amount) {
        if (threshold < 0 || amount < 1 || amount > 10_000) {
            throw new IllegalArgumentException("threshold must be >= 0 and amount 1 to 10000");
        }
        return products.restock(threshold, amount);
    }

    private Pageable pageOf(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("page must be >= 0 and size 1 to 100");
        }
        return PageRequest.of(page, size, Sort.by("id"));
    }
}
