package com.rohit.contractiq.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Payment(
        @NotNull @PositiveOrZero BigDecimal amount,
        @NotBlank String currency,
        @NotNull LocalDate paidOn
) {
}
