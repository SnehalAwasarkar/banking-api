package com.example.cardspayments.repository;

import com.example.cardspayments.entity.PlaceholderPayment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaceholderPaymentRepository extends JpaRepository<PlaceholderPayment, Long> {
}
