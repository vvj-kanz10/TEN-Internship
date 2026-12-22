package com.catalogue.validation;

import com.catalogue.model.Product;
import java.math.BigDecimal;
import java.util.regex.Pattern;

/** Input checks applied before a product is allowed into the catalogue. */
public final class ProductValidator {
    private static final Pattern ID_PATTERN = Pattern.compile("[A-Za-z0-9_-]{1,32}");
    private static final Pattern CONTROL_CHARS = Pattern.compile("\\p{Cntrl}");

    private final int maxNameLength;
    private final BigDecimal maxPrice;

    public ProductValidator(int maxNameLength, BigDecimal maxPrice) {
        this.maxNameLength = maxNameLength;
        this.maxPrice = maxPrice;
    }

    public void validate(Product p) {
        if (p == null) throw new ValidationException("product must not be null");
        if (!ID_PATTERN.matcher(p.getId()).matches()) {
            throw new ValidationException("id must be 1-32 chars of letters, digits, '_' or '-': " + p.getId());
        }
        if (p.getName().length() > maxNameLength) {
            throw new ValidationException("name longer than " + maxNameLength + " chars (id=" + p.getId() + ")");
        }
        if (CONTROL_CHARS.matcher(p.getName()).find() || CONTROL_CHARS.matcher(p.getCategory()).find()) {
            throw new ValidationException("name/category must not contain control characters (id=" + p.getId() + ")");
        }
        if (p.getPrice().compareTo(maxPrice) > 0) {
            throw new ValidationException("price above allowed maximum " + maxPrice + " (id=" + p.getId() + ")");
        }
    }
}
