package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.output.ProductRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SellerDashboardServiceTest {

    private ProductRepositoryPort productRepositoryPort;
    private SellerDashboardService sellerDashboardService;

    @BeforeEach
    void setUp() {
        productRepositoryPort = mock(ProductRepositoryPort.class);
        sellerDashboardService = new SellerDashboardService(productRepositoryPort);
    }

    @Test
    void shouldReturnProductsBySellerId() {
        // Given
        Long sellerId = 10L;
        Product product1 = new Product(
            1L, sellerId, "Laptop", "Desc", "Tech", 
            List.of("url"), Collections.emptyList(), 500000L, "MZN", 5, -25.9692, 32.5732, Instant.now()
        );
        Product product2 = new Product(
            2L, sellerId, "Rato", "Desc", "Tech", 
            List.of("url"), Collections.emptyList(), 10000L, "MZN", 20, -25.9692, 32.5732, Instant.now()
        );

        when(productRepositoryPort.findBySellerId(sellerId)).thenReturn(List.of(product1, product2));

        // When
        List<Product> products = sellerDashboardService.getProductsBySeller(sellerId);

        // Then
        assertNotNull(products);
        assertEquals(2, products.size());
        assertEquals(sellerId, products.get(0).getSellerId());
        assertEquals(sellerId, products.get(1).getSellerId());
        verify(productRepositoryPort, times(1)).findBySellerId(sellerId);
    }
}
