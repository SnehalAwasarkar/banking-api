package com.example.banking.dto;

import com.example.banking.entity.CustomerIdType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CustomerRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Email String email,
        String phone,
        @NotNull @Size(min = 1, max = 20) String idNumber,
        @NotNull CustomerIdType idType,
        @NotNull @PastOrPresent LocalDate dateOfBirth
) {
}
