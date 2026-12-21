package com.catalogue.util;

import com.catalogue.model.Clothing;
import com.catalogue.model.Ebook;
import com.catalogue.model.Electronics;
import com.catalogue.model.Grocery;
import com.catalogue.model.Product;
import com.catalogue.model.SoftwareLicense;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Repeatable mixed catalogue. Same seed gives the same data every run. */
public final class DataGenerator {
    private static final String[] ELECTRONICS = {"Phone", "Speaker", "Laptop", "Headphones", "Camera"};
    private static final String[] CLOTHES = {"Shirt", "Jacket", "Jeans", "Hoodie", "Dress"};
    private static final String[] FOOD = {"Biscuits", "Rice", "Tea", "Noodles", "Honey"};
    private static final String[] BOOKS = {"Java Basics", "Cooking Guide", "Travel Notes", "History Brief"};
    private static final String[] SOFTWARE = {"Antivirus", "Editor Pro", "Photo Suite", "Backup Tool"};
    private static final LocalDate EXPIRY_BASE = LocalDate.of(2027, 1, 1);

    private DataGenerator() {}

    public static List<Product> generate(int count, long seed) {
        Random r = new Random(seed);
        List<Product> list = new ArrayList<>(count);
        for (int i = 1; i <= count; i++) {
            String id = String.format("P%06d", i);
            BigDecimal discount = BigDecimal.valueOf(r.nextInt(31));
            switch (r.nextInt(5)) {
                case 0 -> list.add(new Electronics(id, pick(r, ELECTRONICS) + " " + i, money(r, 50_000), r.nextInt(200),
                        weight(r, 5000), r.nextInt(37), discount));
                case 1 -> list.add(new Clothing(id, pick(r, CLOTHES) + " " + i, money(r, 5_000), r.nextInt(300),
                        weight(r, 1500), Clothing.Size.values()[r.nextInt(Clothing.Size.values().length)], discount));
                case 2 -> list.add(new Grocery(id, pick(r, FOOD) + " " + i, money(r, 1_000), r.nextInt(500),
                        weight(r, 3000), EXPIRY_BASE.plusDays(r.nextInt(400) - 60)));
                case 3 -> list.add(new Ebook(id, pick(r, BOOKS) + " " + i, money(r, 1_500), r.nextInt(1000),
                        1 + r.nextInt(200), 20 + r.nextInt(900), discount));
                default -> list.add(new SoftwareLicense(id, pick(r, SOFTWARE) + " " + i, money(r, 20_000), r.nextInt(1000),
                        50 + r.nextInt(5000), 1 + r.nextInt(3)));
            }
        }
        return list;
    }

    private static String pick(Random r, String[] a) { return a[r.nextInt(a.length)]; }

    /** 1.00 up to maxWhole.00 */
    private static BigDecimal money(Random r, int maxWhole) { return BigDecimal.valueOf(100 + r.nextInt(maxWhole * 100 - 99), 2); }

    /** 0.10 kg up to maxGrams grams */
    private static BigDecimal weight(Random r, int maxGrams) { return BigDecimal.valueOf(100 + r.nextInt(maxGrams), 3); }
}
