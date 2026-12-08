package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.OrderItem;
import com.progtech.backend.core.domain.Payment;
import com.progtech.backend.core.port.input.CompleteOrderCheckoutUseCase;
import com.progtech.backend.core.port.input.CreateOrderUseCase;
import com.progtech.backend.core.port.input.ProcessPaymentUseCase;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CheckoutServiceTest {

    @Mock private CreateOrderUseCase createOrderUseCase;
    @Mock private ProcessPaymentUseCase processPaymentUseCase;
    @Mock private OrderRepositoryPort orderRepository;

    private CheckoutService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        service = new CheckoutService(createOrderUseCase, processPaymentUseCase, orderRepository);
    }

    @Test
    void completeCheckout_createsOrderAndProcessesPayment() {
        Order order = new Order(10L, 5L, List.of(new OrderItem(null, 1L, "P", 1000L, 2)),
                "addr", null, null, "PENDING", 2000L, null);
        when(createOrderUseCase.createOrder(any())).thenReturn(order);

        Payment payment = new Payment(1L, 10L, 2000L, "MZN", "MPESA", "SUCCESS", "TXN-1", null);
        when(processPaymentUseCase.process(any())).thenReturn(payment);

        var cmd = new CompleteOrderCheckoutUseCase.CheckoutCommand(
                5L, List.of(new OrderItem(null, 1L, "P", 1000L, 2)),
                "addr", null, null, "840000000", "MPESA", 2000L
        );

        var result = service.completeCheckout(cmd);

        assertEquals(10L, result.orderId());
        assertEquals("SUCCESS", result.status());
        verify(createOrderUseCase).createOrder(any());
        verify(processPaymentUseCase).process(any());
    }

    @Test
    void completeCheckoutByWebhook_marksOrderPaid() {
        Order order = new Order(10L, 5L, List.of(), "addr", null, null, "PENDING", 1000L, null);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order result = service.completeCheckout(10L, "REF-X");

        assertEquals("PAID", result.getStatus());
    }
}
