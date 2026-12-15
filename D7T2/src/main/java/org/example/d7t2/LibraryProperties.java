package org.example.d7t2;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Settings from application.properties. The app refuses to start if they are invalid. */
@Validated
@ConfigurationProperties(prefix = "library")
public record LibraryProperties(@Min(1) int maxBooks, @Min(1) int maxLoansPerMember) {
}
