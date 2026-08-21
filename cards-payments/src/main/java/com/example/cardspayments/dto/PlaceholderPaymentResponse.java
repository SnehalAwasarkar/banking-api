package com.example.cardspayments.dto;

import java.util.UUID;

public record PlaceholderPaymentResponse(
        UUID customerId,
        UUID accountId
) {
}
