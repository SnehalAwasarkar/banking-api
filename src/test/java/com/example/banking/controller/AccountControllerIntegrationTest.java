package com.example.banking.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.banking.dto.AccountRequest;
import com.example.banking.entity.Customer;
import com.example.banking.entity.CustomerIdType;
import com.example.banking.repository.CustomerRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.LocalDate;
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
class AccountControllerIntegrationTest {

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
        customer.setIdNumber("ID-999");
        customer.setIdType(CustomerIdType.NATIONAL_ID);
        customer.setDateOfBirth(LocalDate.now().minusDays(1));
        customerRepository.save(customer);
        customerId = customer.getId();
    }

    @Test
    void createGetListUpdateAndDeleteAccount() throws Exception {
        AccountRequest createRequest = new AccountRequest(customerId, "ACC-001", "SAVINGS", BigDecimal.valueOf(100));

        String createResponse = mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("ACC-001"))
                .andExpect(jsonPath("$.status").value("PENDING_VERIFICATION"))
                .andExpect(jsonPath("$.customerId").value(customerId))
                .andExpect(jsonPath("$.customerIdNumber").value("ID-999"))
                .andExpect(jsonPath("$.customerIdType").value("NATIONAL_ID"))
                .andExpect(jsonPath("$.customerDateOfBirth").value(LocalDate.now().minusDays(1).toString()))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).get("id").asLong();

        mockMvc.perform(get("/api/accounts/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("SAVINGS"))
                .andExpect(jsonPath("$.customerIdNumber").value("ID-999"));

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        AccountRequest updateRequest = new AccountRequest(customerId, "ACC-001", "CURRENT", BigDecimal.valueOf(250));
        mockMvc.perform(put("/api/accounts/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("CURRENT"))
                .andExpect(jsonPath("$.balance").value(250));

        mockMvc.perform(delete("/api/accounts/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/accounts/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void createWithUnknownCustomerReturnsNotFound() throws Exception {
        AccountRequest request = new AccountRequest(999999L, "ACC-002", "SAVINGS", BigDecimal.ZERO);

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createWithInvalidTypeReturnsBadRequest() throws Exception {
        AccountRequest request = new AccountRequest(customerId, "ACC-003", "CRYPTO", BigDecimal.ZERO);

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
