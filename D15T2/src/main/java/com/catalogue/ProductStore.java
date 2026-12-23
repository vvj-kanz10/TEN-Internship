package com.catalogue;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Thread-safe in-memory store, seeded at startup. */
@Component
public class ProductStore {
    private static final Logger log = LoggerFactory.getLogger(ProductStore.class);
    private final Map<String, Product> bySku = new ConcurrentSkipListMap<>();

    public ProductStore(@Value("${catalogue.seed.count:15000}") int count) {
        if (count < 0 || count > 100_000) throw new IllegalArgumentException("seed count must be 0 to 100000");
        long start = System.nanoTime();
        for (int i = 1; i <= count; i++) {
            add(new Product("SKU-" + i, "Product " + i, BigDecimal.valueOf(100 + (i % 5000), 1), i % 50));
        }
        log.info("TIMING | Seed {} products | {} ms", count, (System.nanoTime() - start) / 1_000_000);
    }

    public Product find(String sku) {
        Product found = bySku.get(sku);
        if (found == null) throw new ProductNotFoundException(sku);
        return found;
    }

    public Product add(Product product) {
        if (bySku.putIfAbsent(product.sku(), product) != null) throw new DuplicateProductException(product.sku());
        return product;
    }

    public List<Product> page(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("page must be >= 0 and size 1 to 100");
        }
        return bySku.values().stream().skip((long) page * size).limit(size).toList();
    }
}
