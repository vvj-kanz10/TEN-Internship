package com.catalogue.repo;

import com.catalogue.model.Product;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;

/**
 * Map: category -> products. Set: the products inside one category (no repeats).
 * Not thread-safe by design (see docs).
 */
public final class InMemoryProductRepository extends InMemoryRepository<String, Product> implements ProductRepository {
    private final NavigableMap<String, Set<Product>> byCategory = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    @Override
    public void add(Product product) {
        super.add(product);
        byCategory.computeIfAbsent(product.getCategory(), k -> new LinkedHashSet<>()).add(product);
    }

    @Override
    public boolean remove(String id) {
        Product old = findById(id).orElse(null);
        if (old == null) return false;
        super.remove(id);
        Set<Product> group = byCategory.get(old.getCategory());
        group.remove(old);
        if (group.isEmpty()) byCategory.remove(old.getCategory());
        return true;
    }

    @Override
    public List<Product> findByCategory(String category) {
        if (category == null) return List.of();
        return List.copyOf(byCategory.getOrDefault(category.trim(), Set.of()));
    }

    @Override
    public Set<String> categories() {
        return Collections.unmodifiableSet(byCategory.navigableKeySet());
    }
}
