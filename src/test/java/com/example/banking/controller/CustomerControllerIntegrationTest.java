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
class CustomerControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void seedCustomers() throws Exception {
        createCustomer(
                new CustomerRequest(
                        "Ada",
                        "Lovelace",
                        "ada@example.com",
                        "1234567890",
                        "12345678",
                        CustomerIdType.PASSPORT,
                        LocalDate.of(1990, 1, 1)
                )
        );

        createCustomer(
                new CustomerRequest(
                        "Grace",
                        "Hopper",
                        "grace@example.com",
                        "5551234567",
                        "55512345",
                        CustomerIdType.NATIONAL_ID,
                        LocalDate.of(1985, 5, 5)
                )
        );

        createCustomer(
                new CustomerRequest(
                        "Alan",
                        "Turing",
                        "alan@EXAMPLE.com",
                        "9990001111",
                        "99900011",
                        CustomerIdType.DRIVING_LICENSE,
                        LocalDate.of(1912, 6, 23)
                )
        );
    }

    private void createCustomer(CustomerRequest request) throws Exception {
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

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
                .andExpect(jsonPath("$", hasSize(4)));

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

    @Test
    void searchWithNonBlankQFiltersByFirstNameAndKeepsResponseShape() throws Exception {
        mockMvc.perform(get("/api/customers").param("q", "ada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName").value("Ada"))
                .andExpect(jsonPath("$[0].email").value("ada@example.com"))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    void searchWithLovekaceMatchesLastName() throws Exception {
        mockMvc.perform(get("/api/customers").param("q", "lovelace"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].lastName").value("Lovelace"));
    }

    @Test
    void searchWithMultiWordQMatchesCombinedFirstAndLast() throws Exception {
        mockMvc.perform(get("/api/customers").param("q", "ada lov"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName").value("Ada"))
                .andExpect(jsonPath("$[0].lastName").value("Lovelace"));
    }

    @Test
    void searchIsCaseInsensitive() throws Exception {
        mockMvc.perform(get("/api/customers").param("q", "ADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email").value("ada@example.com"));
    }

    @Test
    void searchWithExactSingleSpaceBetweenTrimmedNames() throws Exception {
        mockMvc.perform(get("/api/customers").param("q", "  ada  lov "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].idType").value("PASSPORT"))
                .andExpect(jsonPath("$[0].dateOfBirth").value("1990-01-01"));
    }

    @Test
    void searchWithEmptyQBehavesLikeOmittedQ() throws Exception {
        mockMvc.perform(get("/api/customers").param("q", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    void searchWithNonExistentQReturnsEmptyArray() throws Exception {
        mockMvc.perform(get("/api/customers").param("q", "nonexistentxyz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void searchWithSpecialCharactersDoesNotErrorAndIsTreatedAsLiteral() throws Exception {
        mockMvc.perform(get("/api/customers").param("q", "%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/customers").param("q", "'"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/customers").param("q", "_"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
