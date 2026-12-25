package com.catalogue;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** The repository is a Mockito fake, so no real database is used. */
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock ProductRepository repo;
    @InjectMocks ProductService service;

    private static Product product(int stock) {
        return new Product("A1", "Lamp", new BigDecimal("10.00"), stock);
    }

    @Test
    void addSavesCleanedValues() {
        when(repo.save(any(Product.class))).thenAnswer(i -> i.getArgument(0));
        Product saved = service.add("  A1 ", " Lamp ", BigDecimal.TEN, 3);
        assertEquals("A1", saved.getSku());
        assertEquals("Lamp", saved.getName());
        verify(repo).save(saved);
    }

    @Test
    void addRejectsDuplicateSku() {
        when(repo.existsBySku("A1")).thenReturn(true);
        assertThrows(IllegalStateException.class, () -> service.add("A1", "Lamp", BigDecimal.TEN, 1));
        verify(repo, never()).save(any());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "1234567890123456789012345678901"})
    void addRejectsBadSkuWithoutTouchingDatabase(String sku) {
        assertThrows(IllegalArgumentException.class, () -> service.add(sku, "Lamp", BigDecimal.TEN, 1));
        verifyNoInteractions(repo);
    }

    @Test
    void addRejectsBadNamePriceAndStock() {
        assertThrows(IllegalArgumentException.class, () -> service.add("A1", " ", BigDecimal.TEN, 1));
        assertThrows(IllegalArgumentException.class, () -> service.add("A1", "Lamp", null, 1));
        assertThrows(IllegalArgumentException.class, () -> service.add("A1", "Lamp", BigDecimal.ZERO, 1));
        assertThrows(IllegalArgumentException.class, () -> service.add("A1", "Lamp", BigDecimal.TEN, -1));
        verifyNoInteractions(repo);
    }

    @Test
    void findReturnsProduct() {
        Product p = product(5);
        when(repo.findBySku("A1")).thenReturn(Optional.of(p));
        assertSame(p, service.find("A1"));
    }

    @Test
    void findUnknownSkuFails() {
        when(repo.findBySku("NOPE")).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.find("NOPE"));
    }

    @Test
    void sellingAllStockLeavesZero() {
        Product p = product(5);
        when(repo.findBySku("A1")).thenReturn(Optional.of(p));
        when(repo.save(p)).thenReturn(p);
        assertEquals(0, service.sell("A1", 5).getStock());
    }

    @Test
    void sellingTooMuchFails() {
        when(repo.findBySku("A1")).thenReturn(Optional.of(product(5)));
        assertThrows(IllegalStateException.class, () -> service.sell("A1", 6));
        verify(repo, never()).save(any());
    }

    @Test
    void sellingZeroFails() {
        assertThrows(IllegalArgumentException.class, () -> service.sell("A1", 0));
        verifyNoInteractions(repo);
    }

    @Test
    void deleteRemovesTheFoundProduct() {
        Product p = product(1);
        when(repo.findBySku("A1")).thenReturn(Optional.of(p));
        service.delete("A1");
        verify(repo).delete(p);
    }

    @Test
    void databaseFailureIsNotHidden() {
        when(repo.findAll()).thenThrow(new RuntimeException("database down"));
        assertThrows(RuntimeException.class, service::totalStockValue);
    }

    @Test
    void emptyCatalogueIsWorthZero() {
        when(repo.findAll()).thenReturn(Collections.emptyList());
        assertEquals(BigDecimal.ZERO, service.totalStockValue());
    }

    @Test
    void handles20000Records() {
        when(repo.findAll()).thenReturn(Collections.nCopies(20_000, product(2)));
        long start = System.nanoTime();
        BigDecimal total = service.totalStockValue();
        System.out.println("TIMING | Total of 20000 mocked records | "
                + (System.nanoTime() - start) / 1_000_000 + " ms");
        assertEquals(new BigDecimal("400000.00"), total);
    }
}
