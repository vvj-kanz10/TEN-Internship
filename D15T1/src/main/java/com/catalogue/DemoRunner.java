package com.catalogue;

import java.math.BigDecimal;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Seeds the data, runs every query once and prints how long each took. */
@Component
@ConditionalOnProperty(name = "catalogue.demo.enabled", havingValue = "true", matchIfMissing = true)
public class DemoRunner implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoRunner.class);

    private final DataSeeder seeder;
    private final CatalogueService service;
    private final int count;

    public DemoRunner(DataSeeder seeder, CatalogueService service,
                      @Value("${catalogue.seed.count:15000}") int count) {
        this.seeder = seeder;
        this.service = service;
        this.count = count;
    }

    @Override
    public void run(String... args) {
        timed("Seed " + count + " products", () -> seeder.seed(count));
        if (count == 0) return;
        timed("Find by SKU", () -> service.bySku("SKU-1").getName());
        timed("Category page", () -> service.byCategory("Books", 0, 20).getTotalElements());
        timed("Name search", () -> service.search("Product 149", 0, 20).getTotalElements());
        timed("Price range", () -> service.priceRange(BigDecimal.TEN, BigDecimal.valueOf(50), 0, 20).getTotalElements());
        timed("Stats per category", () -> service.stats().size());
        timed("Bulk restock", () -> service.restock(5, 10));
    }

    private void timed(String label, Supplier<Object> work) {
        long start = System.nanoTime();
        Object result = work.get();
        log.info("TIMING | {} | {} ms | result={}", label,
                String.format("%.1f", (System.nanoTime() - start) / 1_000_000.0), result);
    }
}
