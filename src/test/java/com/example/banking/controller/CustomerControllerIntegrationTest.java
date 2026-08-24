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
        CustomerRequest createRequest = new CustomerRequest("Ada", "Lovelace", "ada@example.com", "1234567890");

        String createResponse = mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Ada"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(createResponse).get("id").asLong();

        mockMvc.perform(get("/api/customers/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ada@example.com"));

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        CustomerRequest updateRequest = new CustomerRequest("Ada", "Byron", "ada@example.com", "1234567890");
        mockMvc.perform(put("/api/customers/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName").value("Byron"));

        mockMvc.perform(delete("/api/customers/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/customers/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void createWithInvalidEmailReturnsBadRequest() throws Exception {
        CustomerRequest invalidRequest = new CustomerRequest("Ada", "Lovelace", "not-an-email", "1234567890");

        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    private void createCustomer(String firstName, String lastName, String email) throws Exception {
        CustomerRequest request = new CustomerRequest(firstName, lastName, email, "1234567890");
        mockMvc.perform(post("/api/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    void searchByFirstNameCaseInsensitive() throws Exception {
        createCustomer("Ada", "Lovelace", "ada@example.com");
        createCustomer("Grace", "Hopper", "grace@example.com");

        mockMvc.perform(get("/api/customers").param("q", "ada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName").value("Ada"));

        mockMvc.perform(get("/api/customers").param("q", "ADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName").value("Ada"));
    }

    @Test
    void searchByLastNamePartialMatch() throws Exception {
        createCustomer("Ada", "Lovelace", "ada@example.com");
        createCustomer("Grace", "Hopper", "grace@example.com");

        mockMvc.perform(get("/api/customers").param("q", "lovelace"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].lastName").value("Lovelace"));
    }

    @Test
    void searchByCombinedFirstAndLastName() throws Exception {
        createCustomer("Ada", "Lovelace", "ada@example.com");
        createCustomer("Grace", "Hopper", "grace@example.com");

        mockMvc.perform(get("/api/customers").param("q", "ada lov"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].firstName").value("Ada"));
    }

    @Test
    void searchByEmailSubstring() throws Exception {
        createCustomer("Ada", "Lovelace", "ada@example.com");
        createCustomer("Grace", "Hopper", "grace@example.com");

        mockMvc.perform(get("/api/customers").param("q", "example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void searchWithNoMatchesReturnsEmptyArray() throws Exception {
        createCustomer("Ada", "Lovelace", "ada@example.com");

        mockMvc.perform(get("/api/customers").param("q", "nonexistentxyz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void searchWithBlankQReturnsAllCustomers() throws Exception {
        createCustomer("Ada", "Lovelace", "ada@example.com");
        createCustomer("Grace", "Hopper", "grace@example.com");

        mockMvc.perform(get("/api/customers").param("q", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void searchWithSpecialCharactersDoesNotErrorOrMatchSpuriously() throws Exception {
        createCustomer("Ada", "Lovelace", "ada@example.com");
        createCustomer("Grace", "Hopper", "grace@example.com");

        mockMvc.perform(get("/api/customers").param("q", "100%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/customers").param("q", "a_a"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
