package com.example.banking.repository;

import com.example.banking.entity.Beneficiary;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {

    Optional<Beneficiary> findByIdAndCustomerId(Long id, Long customerId);
}
