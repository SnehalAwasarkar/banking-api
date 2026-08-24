package com.example.banking.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.banking.dto.BeneficiaryRequest;
import com.example.banking.entity.Customer;
import com.example.banking.repository.CustomerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BeneficiaryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CustomerRepository customerRepository;

    private Long customerId;

    @BeforeEach
    void createCustomer() {
        Customer customer = customerRepository.save(
                new Customer("Grace", "Hopper", "grace@example.com", "5551234567"));
        customerId = customer.getId();
    }

    @Test
    void createGetListUpdateAndDeleteBeneficiary() throws Exception {
        BeneficiaryRequest createRequest = new BeneficiaryRequest(
                "Alice Smith",
                "BEN-ACC-001",
                "001",
                "FRIEND"
        );

        String createResponse = mockMvc.perform(post("/api/customers/{customerId}/beneficiaries", customerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Alice Smith"))
                .andExpect(jsonPath("$.relationshipType").value("FRIEND"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.customerId").value(customerId))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).get("id").asLong();

        mockMvc.perform(get("/api/customers/{customerId}/beneficiaries/{id}", customerId, id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("BEN-ACC-001"));

        mockMvc.perform(get("/api/customers/{customerId}/beneficiaries", customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        BeneficiaryRequest updateRequest = new BeneficiaryRequest(
                "Alice Johnson",
                "BEN-ACC-002",
                "002",
                "BUSINESS"
        );

        mockMvc.perform(put("/api/customers/{customerId}/beneficiaries/{id}", customerId, id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Alice Johnson"))
                .andExpect(jsonPath("$.accountNumber").value("BEN-ACC-002"))
                .andExpect(jsonPath("$.relationshipType").value("BUSINESS"));

        mockMvc.perform(delete("/api/customers/{customerId}/beneficiaries/{id}", customerId, id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/customers/{customerId}/beneficiaries/{id}", customerId, id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));
    }

    @Test
    void createWithUnknownCustomerReturnsNotFound() throws Exception {
        BeneficiaryRequest request = new BeneficiaryRequest(
                "Alice Smith",
                "BEN-ACC-001",
                "001",
                "FRIEND"
        );

        mockMvc.perform(post("/api/customers/{customerId}/beneficiaries", 999999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createWithInvalidRelationshipTypeReturnsBadRequest() throws Exception {
        BeneficiaryRequest request = new BeneficiaryRequest(
                "Alice Smith",
                "BEN-ACC-001",
                "001",
                "CRYPTO"
        );

        mockMvc.perform(post("/api/customers/{customerId}/beneficiaries", customerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
