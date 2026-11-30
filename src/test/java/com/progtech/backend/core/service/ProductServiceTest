package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.output.ProductRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    private ProductRepositoryPort productRepositoryPort;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        // Mock da porta de saída (repositório)
        productRepositoryPort = mock(ProductRepositoryPort.class);
        productService = new ProductService(productRepositoryPort);
    }

    @Test
    void shouldCreateProductSuccessfully() {
        // Given
        Product product = new Product(null, "Laptop Pro", 750000L, 5);
        when(productRepositoryPort.save(any(Product.class)))
                .thenReturn(new Product(1L, "Laptop Pro", 750000L, 5));

        // When
        Product savedProduct = productService.createProduct(product);

        // Then
        assertNotNull(savedProduct);
        assertEquals(1L, savedProduct.getId());
        assertEquals("Laptop Pro", savedProduct.getName());
        assertEquals(750000L, savedProduct.getPriceCents());
        verify(productRepositoryPort, times(1)).save(any(Product.class));
    }
}