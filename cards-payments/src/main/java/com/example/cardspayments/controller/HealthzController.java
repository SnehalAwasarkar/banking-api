package com.example.cardspayments.controller;

import com.example.cardspayments.dto.PlaceholderHealthResponse;
import com.example.cardspayments.service.PlaceholderCardsPaymentsService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthzController {

    private final PlaceholderCardsPaymentsService placeholderCardsPaymentsService;

    public HealthzController(PlaceholderCardsPaymentsService placeholderCardsPaymentsService) {
        this.placeholderCardsPaymentsService = placeholderCardsPaymentsService;
    }

    @GetMapping("/api/healthz")
    public Map<String, Object> healthz() {
        PlaceholderHealthResponse response = placeholderCardsPaymentsService.health();
        return Map.of(
                "status", response.status(),
                "cardPlaceholderRows", response.cardPlaceholderRows(),
                "paymentPlaceholderRows", response.paymentPlaceholderRows()
        );
    }
}
