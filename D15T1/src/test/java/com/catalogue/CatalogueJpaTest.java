package com.catalogue;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;

@SpringBootTest(properties = {
        "catalogue.demo.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:test",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class CatalogueJpaTest {
    @Autowired DataSeeder seeder;
    @Autowired CatalogueService service;
    @Autowired ProductRepository products;
    @Autowired CategoryRepository categories;

    @BeforeEach
    void seed() {
        seeder.seed(15_000);
    }

    @Test
    void holds15000Records() {
        assertEquals(15_000, products.count());
        assertEquals(0, seeder.seed(15_000), "seeding twice must not duplicate");
    }

    @Test
    void customQueriesWork() {
        assertEquals("Product 1", service.bySku("SKU-1").getName());
        assertEquals(3_000, service.byCategory("Books", 0, 20).getTotalElements());
        assertEquals(20, service.search("product", 0, 20).getContent().size());
        assertTrue(service.priceRange(BigDecimal.TEN, BigDecimal.TEN, 0, 20).getTotalElements() > 0);
        assertEquals(5, service.stats().size());
    }

    @Test
    void restockChangesLowStockOnly() {
        assertTrue(service.restock(5, 10) > 0);
        assertEquals(0, service.restock(5, 10));
    }

    @Test
    void edgeCases() {
        assertEquals(0, service.search("%", 0, 20).getTotalElements(), "% must be treated as text");
        assertEquals(0, service.search("_", 0, 20).getTotalElements());
        assertEquals(0, service.search("' OR '1'='1", 0, 20).getTotalElements());
        assertTrue(service.byCategory("Nothing", 0, 20).isEmpty());
        assertThrows(NoSuchElementException.class, () -> service.bySku("SKU-0"));
    }

    @Test
    void rejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> service.bySku(" "));
        assertThrows(IllegalArgumentException.class, () -> service.search("a", -1, 20));
        assertThrows(IllegalArgumentException.class, () -> service.search("a", 0, 101));
        assertThrows(IllegalArgumentException.class, () -> service.restock(5, 0));
        assertThrows(IllegalArgumentException.class,
                () -> service.priceRange(BigDecimal.TEN, BigDecimal.ONE, 0, 20));
        Category c = categories.findAll().get(0);
        assertThrows(IllegalArgumentException.class, () -> new Product("X", "x", BigDecimal.ZERO, 1, c));
    }

    @Test
    void databaseRejectsDuplicateSku() {
        Category c = categories.findAll().get(0);
        assertThrows(DataIntegrityViolationException.class,
                () -> products.saveAndFlush(new Product("SKU-1", "Copy", BigDecimal.ONE, 1, c)));
    }
}
