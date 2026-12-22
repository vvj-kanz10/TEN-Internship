package com.catalogue;

import static org.junit.jupiter.api.Assertions.*;

import com.catalogue.model.Product;
import com.catalogue.repo.InMemoryProductRepository;
import com.catalogue.service.CatalogueService;
import com.catalogue.util.DataGenerator;
import com.catalogue.validation.ProductValidator;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Level 14: the catalogue must handle 10,000 records quickly. */
class ScaleTest {
    @Test void handles10000RecordsWithinTimeBudget() {
        CatalogueService s = new CatalogueService(new InMemoryProductRepository(),
                new ProductValidator(100, new BigDecimal("1000000")));
        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
            List<Product> data = DataGenerator.generate(10000, 42);
            assertEquals(10000, s.addAll(data).accepted());
            assertTrue(s.findById("P010000").isPresent());
            assertFalse(s.searchByName("phone").isEmpty());
        });
        assertEquals(10000, s.count());
    }

    @Test void generatorIsRepeatable() {
        assertEquals(DataGenerator.generate(50, 7).get(49).toString(), DataGenerator.generate(50, 7).get(49).toString());
    }
}
