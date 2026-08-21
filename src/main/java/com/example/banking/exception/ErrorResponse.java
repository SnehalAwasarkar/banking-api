package com.example.banking.exception;

public record ErrorResponse(
        int status,
        String message
) {
}
