package com.catalogue;

import static org.junit.jupiter.api.Assertions.*;

import com.catalogue.model.Product;
import com.catalogue.validation.ProductValidator;
import com.catalogue.validation.ValidationException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ValidatorTest {
    private final ProductValidator v = new ProductValidator(20, new BigDecimal("1000"));

    private Product p(String id, String name, String price) {
        return new Product(id, name, "Cat", new BigDecimal(price), 1);
    }

    @Test void acceptsGoodProduct() { assertDoesNotThrow(() -> v.validate(p("OK-1_a", "Nice", "10"))); }

    @Test void rejectsNull() { assertThrows(ValidationException.class, () -> v.validate(null)); }

    @Test void rejectsIdWithSpecialCharacters() {
        assertThrows(ValidationException.class, () -> v.validate(p("a;DROP TABLE", "n", "1")));
        assertThrows(ValidationException.class, () -> v.validate(p("../etc", "n", "1")));
    }

    @Test void rejectsIdOver32Chars() {
        assertThrows(ValidationException.class, () -> v.validate(p("A".repeat(33), "n", "1")));
    }

    @Test void rejectsLongName() {
        assertThrows(ValidationException.class, () -> v.validate(p("a", "x".repeat(21), "1")));
        assertDoesNotThrow(() -> v.validate(p("a", "x".repeat(20), "1")));
    }

    @Test void rejectsControlCharacters() {
        assertThrows(ValidationException.class, () -> v.validate(p("a", "bad\nname", "1")));
    }

    @Test void priceLimitIsInclusive() {
        assertDoesNotThrow(() -> v.validate(p("a", "n", "1000")));
        assertThrows(ValidationException.class, () -> v.validate(p("a", "n", "1000.01")));
    }
}
