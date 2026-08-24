package com.example.banking.dto;

import com.example.banking.entity.Beneficiary;
import com.example.banking.entity.BeneficiaryStatus;
import com.example.banking.entity.RelationshipType;

public record BeneficiaryResponse(
        Long id,
        Long customerId,
        String name,
        String accountNumber,
        String bankCode,
        String relationshipType,
        String status
) {
    public static BeneficiaryResponse from(Beneficiary beneficiary) {
        return new BeneficiaryResponse(
                beneficiary.getId(),
                beneficiary.getCustomer().getId(),
                beneficiary.getName(),
                beneficiary.getAccountNumber(),
                beneficiary.getBankCode(),
                beneficiary.getRelationshipType().name(),
                beneficiary.getStatus().name()
        );
    }
}
