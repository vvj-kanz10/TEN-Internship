package com.catalogue.service;

import com.catalogue.model.Product;
import com.catalogue.repo.ProductRepository;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class CatalogueService {
    private final ProductRepository repo;

    public CatalogueService(ProductRepository repo) {
        this.repo = repo;
    }

    public boolean add(Product p) { return repo.add(p); }

    public Optional<Product> findById(String id) { return repo.findById(id); }

    public PageResult search(SearchQuery query) {
        if (query.page() < 0) throw new IllegalArgumentException("page must be 0 or more");
        if (query.size() < 1 || query.size() > 100) throw new IllegalArgumentException("size must be 1 to 100");
        BigDecimal min = query.minPrice();
        BigDecimal max = query.maxPrice();
        if (min != null && max != null && min.compareTo(max) > 0) {
            throw new IllegalArgumentException("minPrice must not be above maxPrice");
        }
        Comparator<Product> order = order(query.sort());
        String term = query.q() == null ? "" : query.q().trim().toLowerCase(Locale.ROOT);
        String category = query.category() == null ? "" : query.category().trim();

        List<Product> matches = repo.findAll().stream()
                .filter(p -> category.isEmpty() || p.category().equalsIgnoreCase(category))
                .filter(p -> term.isEmpty() || p.name().toLowerCase(Locale.ROOT).contains(term))
                .filter(p -> min == null || p.price().compareTo(min) >= 0)
                .filter(p -> max == null || p.price().compareTo(max) <= 0)
                .sorted(order)
                .toList();

        // long maths so a huge page number cannot overflow
        int from = (int) Math.min((long) query.page() * query.size(), matches.size());
        int to = Math.min(from + query.size(), matches.size());
        return new PageResult(matches.subList(from, to), query.page(), query.size(), matches.size());
    }

    private static Comparator<Product> order(String sort) {
        Comparator<Product> byId = Comparator.comparing(Product::id);
        return switch (sort == null ? "id" : sort) {
            case "id" -> byId;
            case "name" -> Comparator.comparing(Product::name).thenComparing(byId);
            case "price" -> Comparator.comparing(Product::price).thenComparing(byId);
            default -> throw new IllegalArgumentException("sort must be id, name or price");
        };
    }
}
