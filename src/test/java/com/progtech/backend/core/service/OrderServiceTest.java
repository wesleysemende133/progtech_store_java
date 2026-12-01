package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.port.input.CreateOrderUseCase;
import com.progtech.backend.core.port.output.DeliveryStrategy;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    private OrderRepositoryPort orderRepositoryPort;
    private DeliveryStrategy deliveryStrategy;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderRepositoryPort = mock(OrderRepositoryPort.class);
        deliveryStrategy = mock(DeliveryStrategy.class);

        when(deliveryStrategy.calculateFee(anyString())).thenReturn(15000L); // 150.00 MT

        // Instancia o DeliveryContextService real passando a estratégia mockada no mapa
        DeliveryContextService deliveryContextService = new DeliveryContextService(
            Map.of("storeInternalDelivery", deliveryStrategy)
        );

        orderService = new OrderService(orderRepositoryPort, deliveryContextService);
    }

    @Test
    void shouldCreateOrderSuccessfullyAndCalculateTotalInMzn() {
        // Given
        var itemCommand1 = new CreateOrderUseCase.OrderItemCommand(1L, "Teclado Mecânico", 250000L, 1);
        var itemCommand2 = new CreateOrderUseCase.OrderItemCommand(2L, "Rato Gaming", 120000L, 2);
        
        var command = new CreateOrderUseCase.CreateOrderCommand(
            1L,
            "Av. Julius Nyerere, Maputo",
            "STORE_INTERNAL",
            List.of(itemCommand1, itemCommand2)
        );

        when(orderRepositoryPort.save(any(Order.class)))
            .thenAnswer(invocation -> {
                Order o = invocation.getArgument(0);
                return new Order(
                    1L, o.getCustomerId(), o.getItems(), o.getDeliveryAddress(),
                    null, null, o.getStatus(), o.getTotalAmountCents(), o.getCreatedAt()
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
        
        // Itens: 250000 + (120000 * 2) = 490000 + Taxa de entrega (15000) = 505000 cêntimos
        assertEquals(505000L, createdOrder.getTotalAmountCents());
        assertEquals(2, createdOrder.getItems().size());
        
        verify(orderRepositoryPort, times(1)).save(any(Order.class));
        verify(deliveryStrategy, times(1)).dispatchOrder(any(), anyString());
    }
}