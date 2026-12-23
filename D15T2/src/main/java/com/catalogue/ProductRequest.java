package com.catalogue;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank @Size(max = 30) @Pattern(regexp = "[A-Za-z0-9-]+", message = "letters, numbers and - only") String sku,
        @NotBlank @Size(max = 120) String name,
        @NotNull @DecimalMin("0.01") @Digits(integer = 7, fraction = 2) BigDecimal price,
        @NotNull @Min(0) Integer stock) { }
