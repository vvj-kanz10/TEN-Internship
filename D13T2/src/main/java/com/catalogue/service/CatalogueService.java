package com.catalogue.service;

import com.catalogue.model.Grocery;
import com.catalogue.model.Product;
import com.catalogue.pricing.PriceBreakdown;
import com.catalogue.pricing.PricingService;
import com.catalogue.repo.ProductRepository;
import com.catalogue.validation.ProductValidator;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.TreeMap;
import java.util.Map;

public final class CatalogueService {
    private final ProductRepository repo;
    private final ProductValidator validator;
    private final PricingService pricing;

    public CatalogueService(ProductRepository repo, ProductValidator validator, PricingService pricing) {
        this.repo = repo;
        this.validator = validator;
        this.pricing = pricing;
    }

    public void addProduct(Product p) {
        validator.validate(p);
        repo.add(p);
    }

    /** A bad record is reported and skipped; it never stops the whole load. */
    public LoadResult addAll(List<? extends Product> products) {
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

    public List<Product> findByType(String type) { return repo.findByCategory(type); }

    public int count() { return repo.size(); }

    /** Stock value per product type. Works for any type, thanks to polymorphism on type(). */
    public Map<String, BigDecimal> stockValueByType() {
        Map<String, BigDecimal> out = new TreeMap<>();
        for (Product p : repo.findAll()) out.merge(p.type(), p.stockValue(), BigDecimal::add);
        return out;
    }

    /** What one unit of every product would cost a customer, all added up (discount, tax, shipping included). */
    public BigDecimal totalCustomerValue() {
        BigDecimal sum = BigDecimal.ZERO;
        for (Product p : repo.findAll()) sum = sum.add(pricing.quote(p, 1).total());
        return sum;
    }

    public List<Grocery> expiredGroceries(LocalDate today) {
        List<Grocery> out = new ArrayList<>();
        for (Product p : repo.findAll()) {
            if (p instanceof Grocery g && g.isExpired(today)) out.add(g);
        }
        return out;
    }

    /**
     * Sells stock and returns the price. Checks everything first so a failed sale changes nothing.
     * @throws NoSuchElementException if the id is unknown
     * @throws com.catalogue.model.InsufficientStockException if there is not enough stock
     */
    public PriceBreakdown sell(String id, int quantity) {
        Product p = repo.findById(id).orElseThrow(() -> new NoSuchElementException("Unknown product id: " + id));
        PriceBreakdown quote = pricing.quote(p, quantity);
        p.removeStock(quantity);
        return quote;
    }
}
