package com.progtech.backend.adapter.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.progtech.backend.core.port.input.CalculateDeliveryFeeUseCase.FeeEstimateCommand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DeliveryFeeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(roles = {"CUSTOMER", "DELIVERY", "ADMIN"})
    void shouldEstimateFeeSuccessfullyWithCoordinates() throws Exception {
        FeeEstimateCommand command = new FeeEstimateCommand(
                -25.9692, 32.5732,
                -25.9553, 32.5892,
                null
        );

        mockMvc.perform(post("/api/delivery/fee-estimate")
                        .with(csrf()) // Ignora ou fornece o token CSRF se ativo
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feeCents").exists())
                .andExpect(jsonPath("$.currency").value("MZN"))
                .andExpect(jsonPath("$.distanceKm").exists());
    }

    @Test
    @WithMockUser(roles = {"CUSTOMER", "DELIVERY", "ADMIN"})
    void shouldEstimateFeeWithFallbackAddress() throws Exception {
        FeeEstimateCommand command = new FeeEstimateCommand(
                null, null,
                null, null,
                "Av. Julius Nyerere, Maputo"
        );

        mockMvc.perform(post("/api/delivery/fee-estimate")
                        .with(csrf()) // Ignora ou fornece o token CSRF se ativo
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.feeCents").value(10000))
                .andExpect(jsonPath("$.currency").value("MZN"))
                .andExpect(jsonPath("$.distanceKm").value(0.0));
    }
}