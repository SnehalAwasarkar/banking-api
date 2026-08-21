package com.example.banking.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.banking.dto.CustomerRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDate;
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
class CustomerControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createGetListUpdateAndDeleteCustomer() throws Exception {
        CustomerRequest createRequest = new CustomerRequest(
                "Ada",
                "Lovelace",
                "ada@example.com",
                "1234567890",
                "ID-123",
                com.example.banking.entity.CustomerIdType.NATIONAL_ID,
                LocalDate.now().minusDays(1)
        );

        String createResponse = mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Ada"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.idNumber").value("ID-123"))
                .andExpect(jsonPath("$.idType").value("NATIONAL_ID"))
                .andExpect(jsonPath("$.dateOfBirth").value(LocalDate.now().minusDays(1).toString()))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).get("id").asLong();

        mockMvc.perform(get("/api/customers/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ada@example.com"))
                .andExpect(jsonPath("$.idNumber").value("ID-123"))
                .andExpect(jsonPath("$.idType").value("NATIONAL_ID"));

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        CustomerRequest updateRequest = new CustomerRequest(
                "Ada",
                "Byron",
                "ada@example.com",
                "1234567890",
                "ID-456",
                com.example.banking.entity.CustomerIdType.PASSPORT,
                LocalDate.now().minusYears(20)
        );
        mockMvc.perform(put("/api/customers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Byron"))
                .andExpect(jsonPath("$.idNumber").value("ID-456"))
                .andExpect(jsonPath("$.idType").value("PASSPORT"));

        mockMvc.perform(delete("/api/customers/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/customers/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void createWithInvalidEmailReturnsBadRequest() throws Exception {
        CustomerRequest invalidRequest = new CustomerRequest(
                "Ada",
                "Lovelace",
                "not-an-email",
                "1234567890",
                "ID-123",
                com.example.banking.entity.CustomerIdType.NATIONAL_ID,
                LocalDate.now().minusDays(1)
        );

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createWithFutureDateOfBirthReturnsBadRequest() throws Exception {
        CustomerRequest invalidRequest = new CustomerRequest(
                "Ada",
                "Lovelace",
                "ada@example.com",
                "1234567890",
                "ID-123",
                com.example.banking.entity.CustomerIdType.NATIONAL_ID,
                LocalDate.now().plusDays(1)
        );

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
