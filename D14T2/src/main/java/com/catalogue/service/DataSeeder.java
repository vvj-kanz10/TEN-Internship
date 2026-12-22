package com.catalogue.service;

import com.catalogue.model.Product;
import java.math.BigDecimal;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Fills the catalogue at startup with repeatable fake data and logs how long it took. */
@Component
public class DataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String[] CATEGORIES = {"Electronics", "Clothing", "Home", "Books", "Toys", "Sports", "Grocery"};
    private static final String[] NOUNS = {"Phone", "Shirt", "Lamp", "Novel", "Puzzle", "Racket", "Speaker", "Chair"};

    private final CatalogueService service;
    private final int count;

    public DataSeeder(CatalogueService service, @Value("${catalogue.seed.count:10000}") int count) {
        if (count < 0 || count > 1_000_000) {
            throw new IllegalArgumentException("catalogue.seed.count must be 0 to 1000000");
        }
        this.service = service;
        this.count = count;
    }

    @Override
    public void run(String... args) {
        long start = System.nanoTime();
        Random rnd = new Random(42);
        for (int i = 1; i <= count; i++) {
            String noun = NOUNS[rnd.nextInt(NOUNS.length)];
            service.add(new Product(String.format("P%06d", i), noun + " " + i,
                    CATEGORIES[rnd.nextInt(CATEGORIES.length)],
                    BigDecimal.valueOf(100 + rnd.nextInt(499_900), 2), rnd.nextInt(501)));
        }
        log.info("Seeded {} products in {} ms", count, (System.nanoTime() - start) / 1_000_000);
    }
}
