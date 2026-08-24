package com.example.banking.controller;

import com.example.banking.dto.BeneficiaryRequest;
import com.example.banking.dto.BeneficiaryResponse;
import com.example.banking.service.BeneficiaryService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers/{customerId}/beneficiaries")
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    public BeneficiaryController(BeneficiaryService beneficiaryService) {
        this.beneficiaryService = beneficiaryService;
    }

    @PostMapping
    public ResponseEntity<BeneficiaryResponse> create(@PathVariable Long customerId, @Valid @RequestBody BeneficiaryRequest request) {
        BeneficiaryResponse response = BeneficiaryResponse.from(beneficiaryService.create(customerId, request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public List<BeneficiaryResponse> listAll(@PathVariable Long customerId) {
        return beneficiaryService.listAll(customerId).stream().map(BeneficiaryResponse::from).toList();
    }

    @GetMapping("/{id}")
    public BeneficiaryResponse getById(@PathVariable Long customerId, @PathVariable Long id) {
        return BeneficiaryResponse.from(beneficiaryService.getById(customerId, id));
    }

    @PutMapping("/{id}")
    public BeneficiaryResponse update(@PathVariable Long customerId, @PathVariable Long id, @Valid @RequestBody BeneficiaryRequest request) {
        return BeneficiaryResponse.from(beneficiaryService.update(customerId, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long customerId, @PathVariable Long id) {
        beneficiaryService.delete(customerId, id);
        return ResponseEntity.noContent().build();
    }
}
