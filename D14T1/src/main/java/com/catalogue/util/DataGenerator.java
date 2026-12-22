package com.catalogue.util;

import com.catalogue.model.Product;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Builds repeatable fake catalogue data. Same seed gives the same data every run. */
public final class DataGenerator {
    private static final String[] CATEGORIES = {"Electronics", "Clothing", "Home", "Books", "Toys", "Sports", "Grocery"};
    private static final String[] ADJECTIVES = {"Classic", "Smart", "Eco", "Premium", "Compact", "Pro", "Ultra", "Basic"};
    private static final String[] NOUNS = {"Phone", "Shirt", "Lamp", "Novel", "Puzzle", "Racket", "Biscuits", "Speaker", "Jacket", "Chair"};

    private DataGenerator() {}

    public static List<Product> generate(int count, long seed) {
        Random rnd = new Random(seed);
        List<Product> list = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            String id = String.format("P%06d", i);
            String name = ADJECTIVES[rnd.nextInt(ADJECTIVES.length)] + " " + NOUNS[rnd.nextInt(NOUNS.length)] + " " + i;
            String category = CATEGORIES[rnd.nextInt(CATEGORIES.length)];
            BigDecimal price = BigDecimal.valueOf(100 + rnd.nextInt(499_900), 2); // 1.00 - 5000.00
            int stock = rnd.nextInt(501);
            list.add(new Product(id, name, category, price, stock));
        }
        return list;
    }
}
