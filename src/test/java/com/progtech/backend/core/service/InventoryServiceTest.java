package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.input.UpdateStockUseCase;
import com.progtech.backend.core.port.output.ProductRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class InventoryServiceTest {

    private ProductRepositoryPort productRepositoryPort;
    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        productRepositoryPort = mock(ProductRepositoryPort.class);
        inventoryService = new InventoryService(productRepositoryPort);
    }

    @Test
    void shouldDecreaseStockSuccessfully() {
        // Given
        Product existingProduct = new Product(
            1L, 10L, "Laptop Pro", "Descrição", "Eletrónicos", "url", 750000L, "MZN", 10, Instant.now()
        );

        when(productRepositoryPort.findById(1L)).thenReturn(Optional.of(existingProduct));
        when(productRepositoryPort.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        var command = new UpdateStockUseCase.StockUpdateCommand(1L, 3, true);

        // When
        inventoryService.updateStock(command);

        // Then
        assertEquals(7, existingProduct.getStock());
        verify(productRepositoryPort, times(1)).save(existingProduct);
    }

    @Test
    void shouldThrowExceptionWhenDecreasingBeyondAvailableStock() {
        // Given
        Product existingProduct = new Product(
            1L, 10L, "Laptop Pro", "Descrição", "Eletrónicos", "url", 750000L, "MZN", 2, Instant.now()
        );

        when(productRepositoryPort.findById(1L)).thenReturn(Optional.of(existingProduct));

        var command = new UpdateStockUseCase.StockUpdateCommand(1L, 5, true);

        // When & Then
        DomainException exception = assertThrows(
            DomainException.class,
            () -> inventoryService.updateStock(command)
        );

        assertEquals("O stock não pode ser negativo.", exception.getMessage());
        verify(productRepositoryPort, never()).save(any(Product.class));
    }
}