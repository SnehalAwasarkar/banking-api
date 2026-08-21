package com.example.banking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record AccountRequest(
        @NotNull Long customerId,
        @NotBlank String accountNumber,
        @NotBlank String type,
        @NotNull @PositiveOrZero BigDecimal balance
) {
}
