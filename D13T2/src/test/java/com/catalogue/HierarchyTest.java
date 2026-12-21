package com.catalogue;

import static org.junit.jupiter.api.Assertions.*;

import com.catalogue.model.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Inheritance, interfaces and polymorphism. */
class HierarchyTest {
    static BigDecimal bd(String s) { return new BigDecimal(s); }

    static Electronics phone() { return new Electronics("E1", "Phone", bd("1000"), 5, bd("2"), 12, bd("10")); }
    static Clothing shirt() { return new Clothing("C1", "Shirt", bd("100"), 5, bd("0.5"), Clothing.Size.M, bd("0")); }
    static Grocery tea() { return new Grocery("G1", "Tea", bd("50"), 5, bd("0.5"), LocalDate.of(2027, 1, 1)); }
    static Ebook book() { return new Ebook("B1", "Book", bd("200"), 5, 10, 300, bd("10")); }
    static SoftwareLicense soft() { return new SoftwareLicense("S1", "Antivirus", bd("300"), 5, 500, 2); }

    @Test void inheritanceChainIsCorrect() {
        assertTrue(phone() instanceof PhysicalProduct);
        assertTrue(phone() instanceof Product);
        assertTrue(book() instanceof DigitalProduct);
        assertTrue(soft() instanceof Product);
        Product asBase = book();
        assertFalse(asBase instanceof PhysicalProduct);
    }

    @Test void interfacesMatchBusinessRules() {
        assertTrue(phone() instanceof Shippable && phone() instanceof Taxable && phone() instanceof Discountable);
        assertTrue(tea() instanceof Taxable && tea() instanceof Shippable);
        Product grocery = tea(), ebook = book(), software = soft();
        assertFalse(grocery instanceof Discountable);
        assertFalse(ebook instanceof Shippable);
        assertTrue(ebook instanceof Discountable);
        assertFalse(software instanceof Discountable);
    }

    @Test void polymorphicCallsGiveTypeSpecificAnswers() {
        List<Product> all = List.of(phone(), shirt(), tea(), book(), soft());
        assertEquals(List.of("Electronics", "Clothing", "Grocery", "Ebook", "Software"),
                all.stream().map(Product::type).toList());
        assertTrue(all.get(0).describe().contains("12 months"));
        assertTrue(all.get(1).describe().contains("size M"));
        assertTrue(all.get(2).describe().contains("2027-01-01"));
        assertTrue(all.get(3).describe().contains("300 pages"));
        assertTrue(all.get(4).describe().contains("2 year"));
        assertTrue(all.get(0).toString().startsWith("Electronics["));
    }

    @Test void categoryComesFromType() { assertEquals("Grocery", tea().getCategory()); }

    @Test void taxClassesAreSet() {
        assertEquals("electronics", phone().taxClass());
        assertEquals("digital", book().taxClass());
        assertEquals("digital", soft().taxClass());
    }

    @Test void discountAmountUsesPercent() {
        assertEquals(new BigDecimal("100.00"), phone().discountAmount(bd("1000.00")));
        assertEquals(new BigDecimal("0.00"), shirt().discountAmount(bd("100.00")));
    }

    @Test void groceryExpiryIsInclusiveOfToday() {
        Grocery g = tea();
        assertFalse(g.isExpired(LocalDate.of(2027, 1, 1)));
        assertTrue(g.isExpired(LocalDate.of(2027, 1, 2)));
        assertFalse(g.isExpired(LocalDate.of(2026, 12, 31)));
    }

    @Test void equalityIsByIdAcrossSubclasses() {
        Product a = new Ebook("X", "One", bd("1"), 1, 1, 1, bd("0"));
        Product b = new SoftwareLicense("X", "Two", bd("9"), 9, 9, 1);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
