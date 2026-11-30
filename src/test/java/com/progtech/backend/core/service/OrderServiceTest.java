package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.port.input.CreateOrderUseCase;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    private OrderRepositoryPort orderRepositoryPort;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderRepositoryPort = mock(OrderRepositoryPort.class);
        orderService = new OrderService(orderRepositoryPort);
    }

    @Test
    void shouldCreateOrderSuccessfullyAndCalculateTotalInMzn() {
        // Given
        var itemCommand1 = new CreateOrderUseCase.OrderItemCommand(1L, "Teclado Mecânico", 250000L, 1); // 2.500,00 MT
        var itemCommand2 = new CreateOrderUseCase.OrderItemCommand(2L, "Rato Gaming", 120000L, 2);     // 1.200,00 MT cada (total 2.400,00 MT)
        
        var command = new CreateOrderUseCase.CreateOrderCommand(
            1L,
            "Av. Julius Nyerere, Maputo",
            List.of(itemCommand1, itemCommand2)
        );

        when(orderRepositoryPort.save(any(Order.class)))
            .thenAnswer(invocation -> {
                Order o = invocation.getArgument(0);
                return new Order(
                    1L, o.getCustomerId(), o.getItems(), o.getDeliveryAddress()
                );
            });

        // When
        Order createdOrder = orderService.createOrder(command);

        // Then
        assertNotNull(createdOrder);
        assertEquals(1L, createdOrder.getCustomerId());
        assertEquals("MZN", createdOrder.getCurrency());
        assertEquals("PENDING", createdOrder.getStatus());
        assertEquals("Av. Julius Nyerere, Maputo", createdOrder.getDeliveryAddress());
        
        // Total esperado: 250000 + (120000 * 2) = 490000 cêntimos (4.900,00 MT)
        assertEquals(490000L, createdOrder.getTotalAmountCents());
        assertEquals(2, createdOrder.getItems().size());
        
        verify(orderRepositoryPort, times(1)).save(any(Order.class));
    }
}