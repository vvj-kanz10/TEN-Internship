package com.catalogue;

import static org.junit.jupiter.api.Assertions.*;

import com.catalogue.model.Product;
import com.catalogue.repo.InMemoryProductRepository;
import com.catalogue.service.CatalogueService;
import com.catalogue.service.LoadResult;
import com.catalogue.validation.ProductValidator;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class ServiceTest {
    private CatalogueService service() {
        return new CatalogueService(new InMemoryProductRepository(), new ProductValidator(50, new BigDecimal("1000")));
    }

    @Test void bulkLoadSkipsBadRecordsAndReportsThem() {
        var s = service();
        LoadResult r = s.addAll(List.of(
                new Product("A", "Good", "c", BigDecimal.ONE, 1),
                new Product("A", "Duplicate", "c", BigDecimal.ONE, 1),
                new Product("B!", "BadId", "c", BigDecimal.ONE, 1),
                new Product("C", "TooExpensive", "c", new BigDecimal("5000"), 1)));
        assertEquals(1, r.accepted());
        assertEquals(3, r.rejected());
        assertEquals(1, s.count());
    }

    @Test void searchIsCaseInsensitiveAndBlankSafe() {
        var s = service();
        s.addProduct(new Product("A", "Smart Phone", "c", BigDecimal.ONE, 1));
        assertEquals(1, s.searchByName("PHONE").size());
        assertTrue(s.searchByName("  ").isEmpty());
        assertTrue(s.searchByName(null).isEmpty());
        assertTrue(s.searchByName("zzz").isEmpty());
    }

    @Test void totalInventoryValueAddsStockValues() {
        var s = service();
        s.addProduct(new Product("A", "x", "c", new BigDecimal("2.50"), 4));
        s.addProduct(new Product("B", "y", "c", new BigDecimal("1.00"), 0));
        assertEquals(new BigDecimal("10.00"), s.totalInventoryValue());
    }

    @Test void emptyCatalogueTotalIsZero() {
        assertEquals(BigDecimal.ZERO, service().totalInventoryValue());
    }
}
