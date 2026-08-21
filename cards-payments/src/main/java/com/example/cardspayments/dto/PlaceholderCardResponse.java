package com.example.cardspayments.dto;

import java.util.UUID;

public record PlaceholderCardResponse(
        UUID customerId,
        UUID accountId
) {
}
