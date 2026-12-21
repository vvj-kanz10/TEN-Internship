package com.catalogue;

import static org.junit.jupiter.api.Assertions.*;

import com.catalogue.model.*;
import com.catalogue.pricing.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Expected numbers are worked out by hand from the default rules (tax 18/12/5/18 %, shipping 40 + 25/kg, free from 1000). */
class PricingTest {
    private final PricingService pricing = new PricingService(PricingRules.defaults());

    private static BigDecimal bd(String s) { return new BigDecimal(s); }

    @Test void electronicsDiscountedTaxedAndShippedFree() {
        // 1000 - 10% = 900; tax 18% = 162; subtotal 1062 >= 1000 so shipping is free
        Product p = new Electronics("E", "n", bd("1000"), 5, bd("2"), 12, bd("10"));
        PriceBreakdown b = pricing.quote(p, 1);
        assertEquals(new BigDecimal("100.00"), b.discount());
        assertEquals(new BigDecimal("162.00"), b.tax());
        assertEquals(new BigDecimal("0.00"), b.shipping());
        assertEquals(new BigDecimal("1062.00"), b.total());
    }

    @Test void clothingPaysShippingWhenBelowThreshold() {
        // 100 + 12% tax = 112; shipping 40 + 25*1kg = 65; total 177
        Product p = new Clothing("C", "n", bd("100"), 5, bd("1"), Clothing.Size.L, bd("0"));
        assertEquals(new BigDecimal("177.00"), pricing.quote(p, 1).total());
    }

    @Test void digitalHasNoShippingEver() {
        // 200 - 10% = 180; tax 18% = 32.40; total 212.40
        Product p = new Ebook("B", "n", bd("200"), 5, 10, 300, bd("10"));
        PriceBreakdown b = pricing.quote(p, 1);
        assertEquals(new BigDecimal("32.40"), b.tax());
        assertEquals(new BigDecimal("0.00"), b.shipping());
        assertEquals(new BigDecimal("212.40"), b.total());
    }

    @Test void groceryHasTaxButNoDiscount() {
        // 50 + 5% = 52.50; shipping 40 + 25*0.5 = 52.50; total 105.00
        Product p = new Grocery("G", "n", bd("50"), 5, bd("0.5"), LocalDate.of(2030, 1, 1));
        PriceBreakdown b = pricing.quote(p, 1);
        assertEquals(0, b.discount().signum());
        assertEquals(new BigDecimal("105.00"), b.total());
    }

    @Test void quantityScalesTaxAndWeight() {
        // 2 x grocery: (50+2.50)*2 = 105; weight 1kg -> shipping 65; total 170
        Product p = new Grocery("G", "n", bd("50"), 5, bd("0.5"), LocalDate.of(2030, 1, 1));
        PriceBreakdown b = pricing.quote(p, 2);
        assertEquals(new BigDecimal("5.00"), b.tax());
        assertEquals(new BigDecimal("65.00"), b.shipping());
        assertEquals(new BigDecimal("170.00"), b.total());
    }

    @Test void softwareHasNoDiscountNoShipping() {
        // 300 + 18% = 354
        Product p = new SoftwareLicense("S", "n", bd("300"), 5, 100, 1);
        assertEquals(new BigDecimal("354.00"), pricing.quote(p, 1).total());
    }

    @Test void freePriceStillPaysShippingForPhysical() {
        Product p = new Grocery("G", "n", bd("0"), 5, bd("1"), LocalDate.of(2030, 1, 1));
        assertEquals(new BigDecimal("65.00"), pricing.quote(p, 1).total());
    }

    @Test void freeShippingThresholdIsInclusive() {
        // 847.46 + 18% = 999.9628 -> tax 152.54 -> 1000.00 exactly
        Product p = new Electronics("E", "n", bd("847.46"), 5, bd("1"), 1, bd("0"));
        PriceBreakdown b = pricing.quote(p, 1);
        assertEquals(new BigDecimal("1000.00"), b.total());
        assertEquals(new BigDecimal("0.00"), b.shipping());
    }

    @Test void badInputIsRejected() {
        Product p = new SoftwareLicense("S", "n", bd("1"), 5, 1, 1);
        assertThrows(IllegalArgumentException.class, () -> pricing.quote(null, 1));
        assertThrows(IllegalArgumentException.class, () -> pricing.quote(p, 0));
        assertThrows(IllegalArgumentException.class, () -> pricing.quote(p, -3));
    }

    @Test void unknownTaxClassFails() {
        assertThrows(IllegalArgumentException.class, () -> PricingRules.defaults().taxRate("space"));
    }

    @Test void newProductTypeWorksWithoutChangingPricingCode() {
        // A brand-new type defined right here: only declares what it can do.
        class Gift extends Product implements Taxable {
            Gift() { super("GIFT", "Gift card", bd("100"), 1); }
            @Override public String type() { return "Gift"; }
            @Override public String describe() { return "gift"; }
            @Override public String taxClass() { return "digital"; }
        }
        assertEquals(new BigDecimal("118.00"), pricing.quote(new Gift(), 1).total());
    }
}
