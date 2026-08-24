package com.example.banking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BeneficiaryRequest(
        @NotBlank String name,
        @NotBlank String accountNumber,
        @NotBlank String bankCode,
        @NotBlank String relationshipType
) {
}
