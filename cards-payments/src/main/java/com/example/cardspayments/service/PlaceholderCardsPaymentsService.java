package com.example.cardspayments.service;

import com.example.cardspayments.dto.PlaceholderHealthResponse;
import com.example.cardspayments.repository.PlaceholderCardRepository;
import com.example.cardspayments.repository.PlaceholderPaymentRepository;
import org.springframework.stereotype.Service;

@Service
public class PlaceholderCardsPaymentsService {

    private final PlaceholderCardRepository placeholderCardRepository;
    private final PlaceholderPaymentRepository placeholderPaymentRepository;

    public PlaceholderCardsPaymentsService(PlaceholderCardRepository placeholderCardRepository,
                                           PlaceholderPaymentRepository placeholderPaymentRepository) {
        this.placeholderCardRepository = placeholderCardRepository;
        this.placeholderPaymentRepository = placeholderPaymentRepository;
    }

    public PlaceholderHealthResponse health() {
        long cardRows = placeholderCardRepository.count();
        long paymentRows = placeholderPaymentRepository.count();
        return new PlaceholderHealthResponse("UP", cardRows, paymentRows);
    }
}
