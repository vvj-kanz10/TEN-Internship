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

/** Level 13: the catalogue must handle 5,000 records quickly. */
class ScaleTest {
    @Test void handles5000RecordsWithinTimeBudget() {
        CatalogueService s = new CatalogueService(new InMemoryProductRepository(),
                new ProductValidator(100, new BigDecimal("1000000")));
        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
            List<Product> data = DataGenerator.generate(5000, 42);
            assertEquals(5000, s.addAll(data).accepted());
            assertTrue(s.findById("P005000").isPresent());
            assertFalse(s.searchByName("phone").isEmpty());
        });
        assertEquals(5000, s.count());
    }

    @Test void generatorIsRepeatable() {
        assertEquals(DataGenerator.generate(50, 7).get(49).toString(), DataGenerator.generate(50, 7).get(49).toString());
    }
}
