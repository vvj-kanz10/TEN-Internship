package com.catalogue;

import static org.junit.jupiter.api.Assertions.*;

import com.catalogue.model.Product;
import com.catalogue.pricing.*;
import com.catalogue.repo.InMemoryProductRepository;
import com.catalogue.service.CatalogueService;
import com.catalogue.util.DataGenerator;
import com.catalogue.validation.ProductValidator;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Level 13: the catalogue must handle 5,000 mixed records quickly. */
class ScaleTest {
    @Test void handles5000MixedRecordsWithinTimeBudget() {
        CatalogueService s = new CatalogueService(new InMemoryProductRepository(),
                new ProductValidator(100, new BigDecimal("1000000")), new PricingService(PricingRules.defaults()));
        assertTimeoutPreemptively(Duration.ofSeconds(3), () -> {
            List<Product> data = DataGenerator.generate(5000, 42);
            assertEquals(5000, s.addAll(data).accepted());
            assertEquals(5, s.stockValueByType().size());
            assertTrue(s.totalCustomerValue().signum() > 0);
            s.expiredGroceries(LocalDate.of(2027, 1, 1));
        });
        assertEquals(5000, s.count());
    }

    @Test void generatorIsRepeatableAndMixesAllTypes() {
        List<Product> a = DataGenerator.generate(500, 7);
        List<Product> b = DataGenerator.generate(500, 7);
        assertEquals(a.get(499).toString(), b.get(499).toString());
        assertEquals(5, a.stream().map(Product::type).distinct().count());
    }
}
