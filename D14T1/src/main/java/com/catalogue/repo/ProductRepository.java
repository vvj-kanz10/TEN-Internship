package com.catalogue.repo;

import com.catalogue.model.Product;
import java.util.List;
import java.util.Set;

/** Generic repository plus the product-only lookups. */
public interface ProductRepository extends Repository<String, Product> {
    List<Product> findByCategory(String category);
    /** Distinct category names in alphabetical order. */
    Set<String> categories();
}
