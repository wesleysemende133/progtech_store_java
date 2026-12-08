package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.infrastructure.security.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Test
    void shouldAllowAccessToPublicProductsEndpointWithoutToken() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk());
    }

    @Test
    void shouldDenyAccessToSellerEndpointWithoutToken() throws Exception {
        mockMvc.perform(get("/api/seller/dashboard"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAccessToSellerEndpointWithValidSellerToken() throws Exception {
        String token = jwtTokenProvider.generateToken("vendor_test", "ROLE_SELLER");

        mockMvc.perform(get("/api/seller/dashboard")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isNotFound()); // Se a rota específica ainda não tiver controller, passa a auth e retorna 404 em vez de 403
    }

    @Test
    void shouldDenySellerTokenOnAdminEndpoint() throws Exception {
        String sellerToken = jwtTokenProvider.generateToken("vendor_test", "ROLE_SELLER");

        mockMvc.perform(get("/api/admin/metrics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + sellerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowAccessToAdminEndpointWithValidAdminToken() throws Exception {
        // Testa gerando apenas "ADMIN" caso o JwtTokenProvider adicione o ROLE_ automaticamente, 
        // ou mantém "ROLE_ADMIN" se o teu provider aceitar direto. 
        // Vamos alinhar com o formato que o teu JwtTokenProvider processa:
        String adminToken = jwtTokenProvider.generateToken("admin_test", "ADMIN");

        mockMvc.perform(get("/api/admin/metrics")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken))
                .andExpect(status().isNotFound()); 
    }
}