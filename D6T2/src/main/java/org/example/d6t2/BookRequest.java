package org.example.d6t2;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank @Size(max = 100) String title,
        @NotBlank @Size(max = 60) String author,
        @NotNull @Min(1450) @Max(2100) Integer year) {
}
