package com.catalogue.repo;

import com.catalogue.model.Product;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import org.springframework.stereotype.Repository;

/** Thread-safe, id-ordered in-memory store (web requests run in parallel). */
@Repository
public class ProductRepository {
    private final ConcurrentSkipListMap<String, Product> byId = new ConcurrentSkipListMap<>();

    /** @return false if the id is already taken */
    public boolean add(Product p) {
        return byId.putIfAbsent(p.id(), p) == null;
    }

    public Optional<Product> findById(String id) {
        return Optional.ofNullable(byId.get(id));
    }

    public Collection<Product> findAll() {
        return Collections.unmodifiableCollection(byId.values());
    }
}
