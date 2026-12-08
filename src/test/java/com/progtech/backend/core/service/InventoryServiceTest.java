package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.input.UpdateStockUseCase;
import com.progtech.backend.core.port.output.ProductRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class InventoryServiceTest {

    @Mock private ProductRepositoryPort productRepository;
    private InventoryService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new InventoryService(productRepository);
    }

    private Product product(int stock) {
        return new Product(1L, 9L, "P", "d", "c", List.of(), List.of(), 1000L, "MZN", stock, null, null, null);
    }

    @Test
    void updateStock_decreases() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product(10)));
        service.updateStock(new UpdateStockUseCase.StockUpdateCommand(1L, 3, true));
        verify(productRepository).save(argThat(p -> p.getStock() == 7));
    }

    @Test
    void updateStock_increases() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product(10)));
        service.updateStock(new UpdateStockUseCase.StockUpdateCommand(1L, 3, false));
        verify(productRepository).save(argThat(p -> p.getStock() == 13));
    }

    @Test
    void updateStock_throwsWhenNegativeResult() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product(2)));
        assertThrows(DomainException.class,
                () -> service.updateStock(new UpdateStockUseCase.StockUpdateCommand(1L, 5, true)));
    }

    @Test
    void decreaseStock_success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product(10)));
        service.decreaseStock(1L, 4);
        verify(productRepository).save(argThat(p -> p.getStock() == 6));
    }

    @Test
    void decreaseStock_throwsWhenInsufficient() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product(2)));
        assertThrows(DomainException.class, () -> service.decreaseStock(1L, 5));
    }

    @Test
    void decreaseStock_throwsWhenQuantityZero() {
        assertThrows(DomainException.class, () -> service.decreaseStock(1L, 0));
    }
}
