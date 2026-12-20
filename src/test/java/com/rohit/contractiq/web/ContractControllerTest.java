package com.rohit.contractiq.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.ai.openai.api-key=dummy")
@AutoConfigureMockMvc
@ActiveProfiles("offline")
class ContractControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createFetchAndValidateContractEndToEnd() throws Exception {
        String createPayload = """
                {
                  "title": "Cloud Migration Services Agreement",
                  "text": "Agreement between Acme Retail Pvt Ltd and Veridian Cloud Labs. Total fee: INR 5,00,000. Terms: Net 30. Due date: 2026-05-15. Late fee of 2% applies."
                }
                """;

        MvcResult createResult = mockMvc.perform(post("/api/contracts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.extractionSource").value("REGEX"))
                .andExpect(jsonPath("$.terms.currency").value("INR"))
                .andExpect(jsonPath("$.terms.paymentTermsDays").value(30))
                .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long contractId = created.get("id").asLong();

        mockMvc.perform(get("/api/contracts/{id}", contractId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Cloud Migration Services Agreement"));

        String paymentPayload = """
                {
                  "amount": 500000.00,
                  "currency": "INR",
                  "paidOn": "2026-05-10"
                }
                """;

        mockMvc.perform(post("/api/contracts/{id}/validate", contractId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(paymentPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contractId").value(contractId))
                .andExpect(jsonPath("$.valid").value(true));
    }

    @Test
    void missingContractReturns404() throws Exception {
        mockMvc.perform(get("/api/contracts/{id}", 99999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
