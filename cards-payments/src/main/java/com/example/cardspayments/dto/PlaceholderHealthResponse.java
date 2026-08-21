package com.example.cardspayments.dto;

public record PlaceholderHealthResponse(
        String status,
        long cardPlaceholderRows,
        long paymentPlaceholderRows
) {
}
