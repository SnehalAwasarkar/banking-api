package com.example.banking.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.banking.dto.CustomerRequest;
import com.example.banking.entity.CustomerIdType;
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
                "12345678",
                CustomerIdType.PASSPORT,
                LocalDate.of(1990, 1, 1)
        );

        String createResponse = mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Ada"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.idNumber").value("12345678"))
                .andExpect(jsonPath("$.idType").value("PASSPORT"))
                .andExpect(jsonPath("$.dateOfBirth").value("1990-01-01"))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).get("id").asLong();

        mockMvc.perform(get("/api/customers/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ada@example.com"))
                .andExpect(jsonPath("$.idType").value("PASSPORT"));

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        CustomerRequest updateRequest = new CustomerRequest(
                "Ada",
                "Byron",
                "ada@example.com",
                "1234567890",
                "87654321",
                CustomerIdType.NATIONAL_ID,
                LocalDate.of(1992, 2, 2)
        );
        mockMvc.perform(put("/api/customers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Byron"))
                .andExpect(jsonPath("$.idNumber").value("87654321"))
                .andExpect(jsonPath("$.idType").value("NATIONAL_ID"))
                .andExpect(jsonPath("$.dateOfBirth").value("1992-02-02"));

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
                "12345678",
                CustomerIdType.PASSPORT,
                LocalDate.of(1990, 1, 1)
        );

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createWithInvalidIdNumberReturnsBadRequest() throws Exception {
        CustomerRequest invalidRequest = new CustomerRequest(
                "Ada",
                "Lovelace",
                "ada@example.com",
                "1234567890",
                "12AB34",
                CustomerIdType.PASSPORT,
                LocalDate.of(1990, 1, 1)
        );

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createWithTooLongIdNumberReturnsBadRequest() throws Exception {
        CustomerRequest invalidRequest = new CustomerRequest(
                "Ada",
                "Lovelace",
                "ada@example.com",
                "1234567890",
                "123456789012345678901",
                CustomerIdType.PASSPORT,
                LocalDate.of(1990, 1, 1)
        );

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createWithInvalidIdTypeReturnsBadRequest() throws Exception {
        String payload = "{\"firstName\":\"Ada\",\"lastName\":\"Lovelace\",\"email\":\"ada@example.com\",\"phone\":\"1234567890\"," +
                "\"idNumber\":\"12345678\",\"idType\":\"NOT_A_TYPE\",\"dateOfBirth\":\"1990-01-01\"}";

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest());
    }
}
