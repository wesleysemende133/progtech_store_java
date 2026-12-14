package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.input.CreateOrderUseCase;
import com.progtech.backend.core.port.output.DeliveryStrategy;
import com.progtech.backend.core.port.output.DeliveryStrategyResolver;
import com.progtech.backend.core.port.output.DistanceCalculator;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.port.output.ProductRepositoryPort;
import com.progtech.backend.core.service.strategy.GeoDistanceDeliveryStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    @Mock private OrderRepositoryPort orderRepository;
    @Mock private ProductRepositoryPort productRepository;
    @Mock private DeliveryStrategyResolver deliveryStrategyResolver;
    @Mock private DistanceCalculator distanceCalculator;
    @Mock private GeoDistanceDeliveryStrategy geoDistanceDeliveryStrategy;
    @Mock private DeliveryStrategy deliveryStrategy;

    private OrderService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new OrderService(
                orderRepository,
                productRepository,
                deliveryStrategyResolver,
                distanceCalculator,
                geoDistanceDeliveryStrategy
        );
        when(deliveryStrategyResolver.getStrategy(anyString())).thenReturn(deliveryStrategy);
        when(deliveryStrategy.calculateFee(anyString())).thenReturn(500L);
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private Product product(Long id, Long sellerId, int stock) {
        return new Product(id, sellerId, "P", "d", "c", List.of(), List.of(), 1000L, "MZN", stock, null, null, null);
    }

    private CreateOrderUseCase.CreateOrderCommand cmd(Long customerId, Long productId, int qty) {
        return new CreateOrderUseCase.CreateOrderCommand(
                customerId, "addr", null, null, "STORE_INTERNAL",
                List.of(new CreateOrderUseCase.OrderItemCommand(productId, "P", 1000L, qty))
        );
    }

    @Test
    void createOrder_success() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product(1L, 99L, 10)));
        Order result = service.createOrder(cmd(5L, 1L, 2));
        assertNotNull(result);
        assertEquals("PENDING", result.getStatus());
        verify(orderRepository).save(any());
    }

    @Test
    void createOrder_throwsWhenBuyingOwnProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product(1L, 5L, 10)));
        assertThrows(DomainException.class, () -> service.createOrder(cmd(5L, 1L, 2)));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_throwsWhenInsufficientStock() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product(1L, 99L, 1)));
        assertThrows(DomainException.class, () -> service.createOrder(cmd(5L, 1L, 2)));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_throwsWhenProductNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(DomainException.class, () -> service.createOrder(cmd(5L, 1L, 2)));
    }
}
