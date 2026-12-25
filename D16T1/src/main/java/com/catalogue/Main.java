package com.catalogue;

import java.util.List;
import java.util.stream.IntStream;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    /** Loads sample products into the database and times the main operations. */
    @Bean
    CommandLineRunner demo(ProductRepository repo, ProductService service,
                           @Value("${catalogue.seed.count}") int count) {
        return args -> {
            long start = System.nanoTime();
            List<Product> batch = IntStream.rangeClosed(1, count)
                    .mapToObj(i -> new Product("SKU-" + i, "Product " + i,
                            BigDecimal.valueOf(100 + (i % 5000), 1), i % 50))
                    .toList();
            repo.saveAll(batch);
            print("Insert " + count + " products", start);

            start = System.nanoTime();
            service.find("SKU-" + count);
            print("Find one by SKU", start);

            start = System.nanoTime();
            BigDecimal value = service.totalStockValue();
            print("Total stock value (" + value + ")", start);
        };
    }

    private static void print(String what, long start) {
        System.out.println("TIMING | " + what + " | " + (System.nanoTime() - start) / 1_000_000 + " ms");
    }
}
