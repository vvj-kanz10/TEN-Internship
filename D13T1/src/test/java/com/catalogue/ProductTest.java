package com.catalogue;

import static org.junit.jupiter.api.Assertions.*;

import com.catalogue.model.Product;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ProductTest {
    @Test void createsValidProductAndRoundsPrice() {
        Product p = new Product(" A1 ", " Lamp ", "Home", new BigDecimal("9.999"), 3);
        assertEquals("A1", p.getId());
        assertEquals("Lamp", p.getName());
        assertEquals(new BigDecimal("10.00"), p.getPrice());
        assertEquals(new BigDecimal("30.00"), p.stockValue());
    }

    @Test void zeroPriceAndZeroStockAreAllowed() {
        assertDoesNotThrow(() -> new Product("A", "Free", "Promo", BigDecimal.ZERO, 0));
    }

    @Test void rejectsNullAndBlankText() {
        assertThrows(IllegalArgumentException.class, () -> new Product(null, "n", "c", BigDecimal.ONE, 1));
        assertThrows(IllegalArgumentException.class, () -> new Product("a", "   ", "c", BigDecimal.ONE, 1));
        assertThrows(IllegalArgumentException.class, () -> new Product("a", "n", "", BigDecimal.ONE, 1));
    }

    @Test void rejectsNullOrNegativePrice() {
        assertThrows(NullPointerException.class, () -> new Product("a", "n", "c", null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Product("a", "n", "c", new BigDecimal("-0.01"), 1));
    }

    @Test void rejectsNegativeStock() {
        assertThrows(IllegalArgumentException.class, () -> new Product("a", "n", "c", BigDecimal.ONE, -1));
    }

    @Test void equalityIsByIdOnly() {
        Product a = new Product("X", "One", "c", BigDecimal.ONE, 1);
        Product b = new Product("X", "Two", "d", BigDecimal.TEN, 9);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
