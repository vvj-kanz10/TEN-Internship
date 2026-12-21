package com.catalogue;

import static org.junit.jupiter.api.Assertions.*;

import com.catalogue.model.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Bad data must never get into an object, and stock only changes through its own methods. */
class EncapsulationTest {
    private static BigDecimal bd(String s) { return new BigDecimal(s); }

    @Test void baseRulesApplyToEverySubclass() {
        assertThrows(IllegalArgumentException.class, () -> new Ebook(null, "n", bd("1"), 1, 1, 1, bd("0")));
        assertThrows(IllegalArgumentException.class, () -> new Ebook("a", "  ", bd("1"), 1, 1, 1, bd("0")));
        assertThrows(IllegalArgumentException.class, () -> new Ebook("a", "n", bd("-1"), 1, 1, 1, bd("0")));
        assertThrows(NullPointerException.class, () -> new Ebook("a", "n", null, 1, 1, 1, bd("0")));
        assertThrows(IllegalArgumentException.class, () -> new Ebook("a", "n", bd("1"), -1, 1, 1, bd("0")));
    }

    @Test void weightMustBePositiveAndReasonable() {
        assertThrows(IllegalArgumentException.class, () -> new Grocery("a", "n", bd("1"), 1, bd("0"), LocalDate.now()));
        assertThrows(IllegalArgumentException.class, () -> new Grocery("a", "n", bd("1"), 1, bd("-1"), LocalDate.now()));
        assertThrows(IllegalArgumentException.class, () -> new Grocery("a", "n", bd("1"), 1, null, LocalDate.now()));
        assertThrows(IllegalArgumentException.class, () -> new Grocery("a", "n", bd("1"), 1, bd("1000.01"), LocalDate.now()));
        assertDoesNotThrow(() -> new Grocery("a", "n", bd("1"), 1, bd("1000"), LocalDate.now()));
    }

    @Test void discountMustBeBetween0And90() {
        assertThrows(IllegalArgumentException.class, () -> new Ebook("a", "n", bd("1"), 1, 1, 1, bd("-1")));
        assertThrows(IllegalArgumentException.class, () -> new Ebook("a", "n", bd("1"), 1, 1, 1, bd("90.01")));
        assertThrows(IllegalArgumentException.class, () -> new Ebook("a", "n", bd("1"), 1, 1, 1, null));
        assertDoesNotThrow(() -> new Ebook("a", "n", bd("1"), 1, 1, 1, bd("90")));
    }

    @Test void subclassSpecificFieldsAreChecked() {
        assertThrows(IllegalArgumentException.class, () -> new Electronics("a", "n", bd("1"), 1, bd("1"), -1, bd("0")));
        assertThrows(IllegalArgumentException.class, () -> new Electronics("a", "n", bd("1"), 1, bd("1"), 121, bd("0")));
        assertThrows(IllegalArgumentException.class, () -> new Clothing("a", "n", bd("1"), 1, bd("1"), null, bd("0")));
        assertThrows(IllegalArgumentException.class, () -> new Grocery("a", "n", bd("1"), 1, bd("1"), null));
        assertThrows(IllegalArgumentException.class, () -> new Ebook("a", "n", bd("1"), 1, 0, 1, bd("0")));
        assertThrows(IllegalArgumentException.class, () -> new Ebook("a", "n", bd("1"), 1, 1, 0, bd("0")));
        assertThrows(IllegalArgumentException.class, () -> new SoftwareLicense("a", "n", bd("1"), 1, 1, 0));
    }

    @Test void priceIsRoundedToTwoDecimals() {
        assertEquals(new BigDecimal("10.00"), new SoftwareLicense("a", "n", bd("9.995"), 1, 1, 1).getPrice());
    }

    @Test void removeStockReducesAndRejectsBadQuantities() {
        Product p = new SoftwareLicense("a", "n", bd("1"), 5, 1, 1);
        p.removeStock(2);
        assertEquals(3, p.getStock());
        assertThrows(IllegalArgumentException.class, () -> p.removeStock(0));
        assertThrows(IllegalArgumentException.class, () -> p.removeStock(-1));
        assertEquals(3, p.getStock());
    }

    @Test void cannotSellMoreThanInStockAndNothingChanges() {
        Product p = new SoftwareLicense("a", "n", bd("1"), 3, 1, 1);
        assertThrows(InsufficientStockException.class, () -> p.removeStock(4));
        assertEquals(3, p.getStock());
        p.removeStock(3);
        assertEquals(0, p.getStock());
    }

    @Test void addStockWorksAndGuardsOverflow() {
        Product p = new SoftwareLicense("a", "n", bd("1"), Integer.MAX_VALUE, 1, 1);
        assertThrows(IllegalArgumentException.class, () -> p.addStock(1));
        Product q = new SoftwareLicense("b", "n", bd("1"), 1, 1, 1);
        q.addStock(4);
        assertEquals(5, q.getStock());
        assertThrows(IllegalArgumentException.class, () -> q.addStock(0));
    }

    @Test void idAndNameAreTrimmed() {
        Product p = new SoftwareLicense("  a  ", "  n  ", bd("1"), 1, 1, 1);
        assertEquals("a", p.getId());
        assertEquals("n", p.getName());
    }
}
