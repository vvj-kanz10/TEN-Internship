package com.catalogue;

import static org.junit.jupiter.api.Assertions.*;

import com.catalogue.model.*;
import com.catalogue.pricing.*;
import com.catalogue.repo.InMemoryProductRepository;
import com.catalogue.service.CatalogueService;
import com.catalogue.service.LoadResult;
import com.catalogue.validation.ProductValidator;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

class ServiceTest {
    private static BigDecimal bd(String s) { return new BigDecimal(s); }

    private CatalogueService service() {
        return new CatalogueService(new InMemoryProductRepository(),
                new ProductValidator(50, bd("100000")), new PricingService(PricingRules.defaults()));
    }

    @Test void bulkLoadSkipsBadRecordsAndReportsThem() {
        var s = service();
        LoadResult r = s.addAll(List.of(
                new SoftwareLicense("A", "Good", bd("1"), 1, 1, 1),
                new SoftwareLicense("A", "Duplicate", bd("1"), 1, 1, 1),
                new SoftwareLicense("B!", "BadId", bd("1"), 1, 1, 1),
                new SoftwareLicense("C", "TooExpensive", bd("999999"), 1, 1, 1)));
        assertEquals(1, r.accepted());
        assertEquals(3, r.rejected());
    }

    @Test void stockValueByTypeGroupsPolymorphically() {
        var s = service();
        s.addProduct(new SoftwareLicense("A", "a", bd("10"), 2, 1, 1));
        s.addProduct(new SoftwareLicense("B", "b", bd("5"), 1, 1, 1));
        s.addProduct(new Ebook("C", "c", bd("3"), 3, 1, 1, bd("0")));
        var m = s.stockValueByType();
        assertEquals(new BigDecimal("25.00"), m.get("Software"));
        assertEquals(new BigDecimal("9.00"), m.get("Ebook"));
        assertEquals(2, m.size());
        assertEquals(2, s.findByType("software").size());
    }

    @Test void emptyCatalogueTotalsAreZero() {
        assertEquals(BigDecimal.ZERO, service().totalCustomerValue());
        assertTrue(service().stockValueByType().isEmpty());
    }

    @Test void expiredGroceriesOnlyReturnsExpiredGroceries() {
        var s = service();
        s.addProduct(new Grocery("G1", "old", bd("1"), 1, bd("1"), LocalDate.of(2026, 1, 1)));
        s.addProduct(new Grocery("G2", "fresh", bd("1"), 1, bd("1"), LocalDate.of(2030, 1, 1)));
        s.addProduct(new SoftwareLicense("S1", "soft", bd("1"), 1, 1, 1));
        var expired = s.expiredGroceries(LocalDate.of(2026, 6, 1));
        assertEquals(1, expired.size());
        assertEquals("G1", expired.get(0).getId());
    }

    @Test void sellReducesStockAndReturnsPrice() {
        var s = service();
        s.addProduct(new SoftwareLicense("S1", "soft", bd("300"), 5, 1, 1));
        PriceBreakdown b = s.sell("S1", 2);
        assertEquals(new BigDecimal("708.00"), b.total());
        assertEquals(3, s.findById("S1").orElseThrow().getStock());
    }

    @Test void failedSaleChangesNothing() {
        var s = service();
        s.addProduct(new SoftwareLicense("S1", "soft", bd("300"), 1, 1, 1));
        assertThrows(InsufficientStockException.class, () -> s.sell("S1", 2));
        assertEquals(1, s.findById("S1").orElseThrow().getStock());
        assertThrows(NoSuchElementException.class, () -> s.sell("NOPE", 1));
        assertThrows(IllegalArgumentException.class, () -> s.sell("S1", 0));
        assertEquals(1, s.findById("S1").orElseThrow().getStock());
    }
}
