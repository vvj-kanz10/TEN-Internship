package com.catalogue;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Fills an empty database with sample products, using JDBC batching. */
@Component
public class DataSeeder {
    private static final List<String> CATEGORIES = List.of("Books", "Electronics", "Home", "Sports", "Toys");

    private final CategoryRepository categories;
    private final ProductRepository products;

    public DataSeeder(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    @Transactional
    public int seed(int count) {
        if (count < 0 || count > 100_000) throw new IllegalArgumentException("seed count must be 0 to 100000");
        if (count == 0 || products.count() > 0) return 0;

        List<Category> saved = categories.saveAll(CATEGORIES.stream().map(Category::new).toList());
        List<Product> batch = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            batch.add(new Product("SKU-" + i, "Product " + i,
                    BigDecimal.valueOf(100 + (i % 5000), 1), i % 50, saved.get(i % saved.size())));
        }
        products.saveAll(batch);
        return count;
    }
}
