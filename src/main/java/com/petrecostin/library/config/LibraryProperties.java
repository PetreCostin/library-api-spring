package com.petrecostin.library.config;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Lending rules, configurable in application.yml under the "library" prefix. */
@Validated
@ConfigurationProperties(prefix = "library")
public record LibraryProperties(
        @Min(1) int maxActiveLoans,
        @Min(1) int loanDays,
        @DecimalMin("0.00") BigDecimal lateFeePerDay) {
}
