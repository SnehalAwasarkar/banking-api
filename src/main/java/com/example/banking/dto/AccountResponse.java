package com.example.banking.dto;

import com.example.banking.entity.Account;
import com.example.banking.entity.CustomerIdType;
import java.math.BigDecimal;
import java.time.LocalDate;

public record AccountResponse(
        Long id,
        Long customerId,
        String accountNumber,
        String type,
        BigDecimal balance,
        String status,
        String customerIdNumber,
        CustomerIdType customerIdType,
        LocalDate customerDateOfBirth
) {
    public static AccountResponse from(Account account) {
        if (account.getCustomer() == null) {
            return new AccountResponse(
                    account.getId(),
                    null,
                    account.getAccountNumber(),
                    account.getType().name(),
                    account.getBalance(),
                    account.getStatus().name(),
                    null,
                    null,
                    null
            );
        }

        return new AccountResponse(
                account.getId(),
                account.getCustomer().getId(),
                account.getAccountNumber(),
                account.getType().name(),
                account.getBalance(),
                account.getStatus().name(),
                account.getCustomer().getIdNumber(),
                account.getCustomer().getIdType(),
                account.getCustomer().getDateOfBirth()
        );
    }
}
