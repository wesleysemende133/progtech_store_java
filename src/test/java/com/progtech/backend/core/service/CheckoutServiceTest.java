package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.OrderItem;
import com.progtech.backend.core.domain.Payment;
import com.progtech.backend.core.port.input.CompleteOrderCheckoutUseCase;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.port.output.PaymentGatewayPort;
import com.progtech.backend.core.port.output.PaymentRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class CheckoutServiceTest {

    private OrderRepositoryPort orderRepository;
    private PaymentRepositoryPort paymentRepository;
    private PaymentGatewayPort paymentGateway;
    private CheckoutService checkoutService;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepositoryPort.class);
        paymentRepository = mock(PaymentRepositoryPort.class);
        paymentGateway = mock(PaymentGatewayPort.class);
        
        List<PaymentGatewayPort> gateways = Collections.singletonList(paymentGateway);
        checkoutService = new CheckoutService(orderRepository, paymentRepository, gateways);
    }

    @Test
    void shouldCompleteCheckoutSuccessfully() {
        // Arrange
        OrderItem item = new OrderItem(1L, 10L, "Produto Exemplo", 5000L, 2);
        List<OrderItem> items = Collections.singletonList(item);
        
        String phoneNumber = "841234567";

        var command = new CompleteOrderCheckoutUseCase.CheckoutCommand(
            1L,
            items,
            "Av. Julius Nyerere, Maputo",
            null,
            null,
            phoneNumber,
            "MPESA",
            10000L
        );

        Order order = new Order(
            1L,
            1L,
            items,
            "Av. Julius Nyerere, Maputo",
            null,
            null,
            "PENDING",
            10000L,
            OffsetDateTime.now()
        );

        when(orderRepository.save(any(Order.class))).thenReturn(order);
        when(paymentGateway.supports(eq("MPESA"))).thenReturn(true);
        when(paymentGateway.process(any(Payment.class), eq(phoneNumber))).thenReturn(true);

        Payment savedPayment = new Payment(1L, 1L, 10000L, "MZN", "MPESA", "SUCCESS", "TXN-12345", OffsetDateTime.now());
        when(paymentRepository.save(any(Payment.class))).thenReturn(savedPayment);

        // Act
        CompleteOrderCheckoutUseCase.CheckoutResult result = checkoutService.completeCheckout(command);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.orderId());
        assertEquals(10000L, result.totalAmountCents());
        assertEquals("SUCCESS", result.status());

        verify(orderRepository, atLeastOnce()).save(any(Order.class));
        verify(paymentGateway, times(1)).supports(eq("MPESA"));
        verify(paymentGateway, times(1)).process(any(Payment.class), eq(phoneNumber));
        verify(paymentRepository, atLeastOnce()).save(any(Payment.class));
    }

    @Test
    void shouldCompletePaymentSuccessfullyViaWebhookCallback() {
        // Arrange
        OrderItem item = new OrderItem(1L, 10L, "Produto Exemplo", 5000L, 1);
        List<OrderItem> items = Collections.singletonList(item);
        
        Order order = new Order(1L, 100L, items, "Maputo", null, null, "PENDING", 5000L, OffsetDateTime.now());
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        Payment payment = new Payment(1L, 1L, 5000L, "MZN", "MPESA", "PENDING", "TXN-12345", OffsetDateTime.now());
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(payment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(payment);

        // Act
        Order result = checkoutService.completeCheckout(1L, "REF-998877");

        // Assert
        assertNotNull(result);
        assertEquals("PAID", result.getStatus());
        verify(orderRepository, times(1)).findById(1L);
        verify(orderRepository, times(1)).save(order);
        verify(paymentRepository, times(1)).findById(1L);
        verify(paymentRepository, times(1)).save(payment);
    }
}