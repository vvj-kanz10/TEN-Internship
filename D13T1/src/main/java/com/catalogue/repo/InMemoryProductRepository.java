package com.catalogue.repo;

import com.catalogue.model.Product;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Fast in-memory store: O(1) lookup by id and by category. Not thread-safe by design (see docs). */
public final class InMemoryProductRepository implements ProductRepository {
    private final Map<String, Product> byId = new LinkedHashMap<>();
    private final Map<String, List<Product>> byCategory = new HashMap<>();

    @Override
    public void add(Product product) {
        if (product == null) throw new IllegalArgumentException("product must not be null");
        if (byId.containsKey(product.getId())) {
            throw new IllegalStateException("Duplicate product id: " + product.getId());
        }
        byId.put(product.getId(), product);
        byCategory.computeIfAbsent(product.getCategory().toLowerCase(Locale.ROOT), k -> new ArrayList<>()).add(product);
    }

    @Override
    public Optional<Product> findById(String id) {
        return Optional.ofNullable(id == null ? null : byId.get(id.trim()));
    }

    @Override
    public List<Product> findByCategory(String category) {
        if (category == null) return List.of();
        return Collections.unmodifiableList(byCategory.getOrDefault(category.trim().toLowerCase(Locale.ROOT), List.of()));
    }

    @Override
    public List<Product> findAll() {
        return List.copyOf(byId.values());
    }

    @Override
    public int size() { return byId.size(); }
}
