package com.example.banking.dto;

import com.example.banking.entity.Customer;
import com.example.banking.entity.CustomerIdType;
import java.time.LocalDate;

public record CustomerResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String status,

        String idNumber,
        CustomerIdType idType,
        LocalDate dateOfBirth
) {
    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getStatus().name(),

                customer.getIdNumber(),
                customer.getIdType(),
                customer.getDateOfBirth()
        );
    }
}
