package com.catalogue.repo;

import com.catalogue.model.Product;
import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    /** @throws IllegalStateException if a product with the same id already exists */
    void add(Product product);
    Optional<Product> findById(String id);
    List<Product> findByCategory(String category);
    List<Product> findAll();
    int size();
}
