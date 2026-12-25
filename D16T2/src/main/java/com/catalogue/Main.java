package com.catalogue;

import java.math.BigDecimal;
import java.util.stream.IntStream;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.context.annotation.Bean;

@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }

    @Bean
    CommandLineRunner seed(ProductRepository repo, @Value("${catalogue.seed.count}") int count) {
        return args -> {
            long start = System.nanoTime();
            repo.saveAll(IntStream.rangeClosed(1, count)
                    .mapToObj(i -> new Product("SKU-" + i, "Product " + i,
                            BigDecimal.valueOf(100 + (i % 5000), 1), i % 50))
                    .toList());
            LoggerFactory.getLogger(Main.class).info("TIMING | Insert {} products | {} ms",
                    count, (System.nanoTime() - start) / 1_000_000);
        };
    }
}
