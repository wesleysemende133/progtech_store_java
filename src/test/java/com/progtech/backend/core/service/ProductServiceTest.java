package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.output.ProductRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    private ProductRepositoryPort productRepositoryPort;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        productRepositoryPort = mock(ProductRepositoryPort.class);
        productService = new ProductService(productRepositoryPort);
    }

    @Test
    void shouldFindProductByIdSuccessfully() {
        // Given
        Product product = new Product(
            1L, 
            10L, 
            "Monitor", 
            "Descrição", 
            "Eletrónicos", 
            List.of("url"), 
            List.of("Preto", "Prateado"), 
            1500000L, 
            "MZN", 
            10, 
            -25.9692, 
            32.5732, 
            Instant.now()
        );

        when(productRepositoryPort.findById(1L)).thenReturn(Optional.of(product));

        // When
        Optional<Product> found = productService.findProductById(1L);

        // Then
        assertTrue(found.isPresent());
        assertEquals("Monitor", found.get().getName());
        assertEquals(2, found.get().getAvailableColors().size());
        verify(productRepositoryPort, times(1)).findById(1L);
    }
}
