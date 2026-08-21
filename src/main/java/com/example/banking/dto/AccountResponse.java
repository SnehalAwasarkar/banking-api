package com.example.banking.dto;

import com.example.banking.entity.Account;
import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        Long customerId,
        String accountNumber,
        String type,
        BigDecimal balance,
        String status
) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getCustomer().getId(),
                account.getAccountNumber(),
                account.getType().name(),
                account.getBalance(),
                account.getStatus().name()
        );
    }
}
