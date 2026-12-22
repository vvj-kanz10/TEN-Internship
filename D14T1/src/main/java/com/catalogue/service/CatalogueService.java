package com.catalogue.service;

import com.catalogue.model.Product;
import com.catalogue.repo.ProductRepository;
import com.catalogue.validation.ProductValidator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public final class CatalogueService {
    private final ProductRepository repo;
    private final ProductValidator validator;

    public CatalogueService(ProductRepository repo, ProductValidator validator) {
        this.repo = repo;
        this.validator = validator;
    }

    public void addProduct(Product p) {
        validator.validate(p);
        repo.add(p);
    }

    /** Loads many products. A bad record is reported and skipped; it never stops the whole load. */
    public LoadResult addAll(List<Product> products) {
        int ok = 0;
        List<String> rejections = new ArrayList<>();
        for (Product p : products) {
            try {
                addProduct(p);
                ok++;
            } catch (RuntimeException e) {
                rejections.add(e.getMessage());
            }
        }
        return new LoadResult(ok, rejections);
    }

    public Optional<Product> findById(String id) { return repo.findById(id); }

    public List<Product> findByCategory(String category) { return repo.findByCategory(category); }

    /** Case-insensitive "contains" search on name. Blank term returns nothing. */
    public List<Product> searchByName(String term) {
        if (term == null || term.isBlank()) return List.of();
        String needle = term.trim().toLowerCase(Locale.ROOT);
        List<Product> hits = new ArrayList<>();
        for (Product p : repo.findAll()) {
            if (p.getName().toLowerCase(Locale.ROOT).contains(needle)) hits.add(p);
        }
        return hits;
    }

    public boolean removeProduct(String id) { return repo.remove(id); }

    public Set<String> categories() { return repo.categories(); }

    /** Cheapest first; equal prices are ordered by id so results are stable. */
    public List<Product> sortedByPrice() {
        return repo.findAllSorted(Comparator.comparing(Product::getPrice).thenComparing(Product::getId));
    }

    public BigDecimal totalInventoryValue() {
        BigDecimal sum = BigDecimal.ZERO;
        for (Product p : repo.findAll()) sum = sum.add(p.stockValue());
        return sum;
    }

    public int count() { return repo.size(); }
}
