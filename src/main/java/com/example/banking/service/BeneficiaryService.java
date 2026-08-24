package com.example.banking.service;

import com.example.banking.dto.BeneficiaryRequest;
import com.example.banking.entity.Beneficiary;
import com.example.banking.entity.BeneficiaryStatus;
import com.example.banking.entity.RelationshipType;
import com.example.banking.exception.ResourceNotFoundException;
import com.example.banking.repository.BeneficiaryRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final CustomerService customerService;

    public BeneficiaryService(BeneficiaryRepository beneficiaryRepository, CustomerService customerService) {
        this.beneficiaryRepository = beneficiaryRepository;
        this.customerService = customerService;
    }

    public Beneficiary create(Long customerId, BeneficiaryRequest request) {
        var customer = customerService.getById(customerId);
        RelationshipType relationshipType = parseRelationshipType(request.relationshipType());
        Beneficiary beneficiary = new Beneficiary(
                customer,
                request.name(),
                request.accountNumber(),
                request.bankCode(),
                relationshipType
        );
        return beneficiaryRepository.save(beneficiary);
    }

    public Beneficiary getById(Long customerId, Long id) {
        return beneficiaryRepository.findByIdAndCustomerId(id, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Beneficiary not found: " + id));
    }

    public List<Beneficiary> listAll(Long customerId) {
        return beneficiaryRepository.findAll().stream()
                .filter(b -> b.getCustomer().getId().equals(customerId))
                .toList();
    }

    public Beneficiary update(Long customerId, Long id, BeneficiaryRequest request) {
        Beneficiary beneficiary = getById(customerId, id);
        beneficiary.setName(request.name());
        beneficiary.setAccountNumber(request.accountNumber());
        beneficiary.setBankCode(request.bankCode());
        beneficiary.setRelationshipType(parseRelationshipType(request.relationshipType()));
        return beneficiaryRepository.save(beneficiary);
    }

    public void delete(Long customerId, Long id) {
        Beneficiary beneficiary = getById(customerId, id);
        beneficiary.setStatus(BeneficiaryStatus.INACTIVE);
        beneficiaryRepository.save(beneficiary);
    }

    private RelationshipType parseRelationshipType(String relationshipType) {
        try {
            return RelationshipType.valueOf(relationshipType.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid relationship type: " + relationshipType);
        }
    }
}
