package com.catalogue.web;

import com.catalogue.model.Product;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** What a client may send to create a product. */
public record ProductRequest(
        @NotBlank @Pattern(regexp = "[A-Za-z0-9_-]{1,32}", message = "1-32 letters, digits, _ or -") String id,
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 50) String category,
        @NotNull @DecimalMin("0.00") @DecimalMax("1000000") @Digits(integer = 7, fraction = 2) BigDecimal price,
        @NotNull @Min(0) @Max(1000000) Integer stock) {

    Product toProduct() {
        return new Product(id, name.trim(), category.trim(), price, stock);
    }
}
