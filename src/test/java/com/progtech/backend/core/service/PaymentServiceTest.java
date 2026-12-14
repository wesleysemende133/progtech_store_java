package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.Payment;
import com.progtech.backend.core.port.input.ProcessPaymentUseCase;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.port.output.PaymentGatewayPort;
import com.progtech.backend.core.port.output.PaymentRepositoryPort;
import com.progtech.backend.core.port.output.ProductRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class PaymentServiceTest {

    @Mock private PaymentRepositoryPort paymentRepository;
    @Mock private OrderRepositoryPort orderRepository;
    @Mock private ProductRepositoryPort productRepository;
    @Mock private PaymentGatewayPort gateway;
    @Mock private DeliveryService deliveryService;

    private PaymentService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(gateway.supports("MPESA")).thenReturn(true);
        service = new PaymentService(paymentRepository, orderRepository, productRepository, List.of(gateway), deliveryService);
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void process_marksSuccessWhenGatewaySucceeds() {
        Order order = new Order(1L, 5L, List.of(), "addr", null, null, "PENDING", 1000L, null);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(gateway.process(any(), anyString())).thenReturn(true);
        var cmd = new ProcessPaymentUseCase.ProcessPaymentCommand(1L, 1000L, "MPESA", "840000000");

        Payment result = service.process(cmd);

        assertEquals("SUCCESS", result.getStatus());
        assertNotNull(result.getTransactionId());
        verify(paymentRepository, times(2)).save(any());
    }

    @Test
    void process_marksFailedWhenGatewayFails() {
        Order order = new Order(1L, 5L, List.of(), "addr", null, null, "PENDING", 1000L, null);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(gateway.process(any(), anyString())).thenReturn(false);
        var cmd = new ProcessPaymentUseCase.ProcessPaymentCommand(1L, 1000L, "MPESA", "840000000");

        Payment result = service.process(cmd);

        assertEquals("FAILED", result.getStatus());
        verify(paymentRepository, times(2)).save(any());
    }

    @Test
    void process_throwsWhenGatewayNotSupported() {
        var cmd = new ProcessPaymentUseCase.ProcessPaymentCommand(1L, 1000L, "VODACOM", "840000000");
        assertThrows(DomainException.class, () -> service.process(cmd));
    }

    @Test
    void processCallback_validatesAmount() {
        Payment p = new Payment(1L, 10L, 1000L, "MZN", "MPESA", "PENDING", "TXN-1", null);
        when(paymentRepository.findByTransactionId("TXN-1")).thenReturn(Optional.of(p));

        assertThrows(DomainException.class,
                () -> service.processCallback("TXN-1", "REF", 500L, true, "MPESA"));
    }

    @Test
    void processCallback_marksOrderPaid() {
        Payment p = new Payment(1L, 10L, 1000L, "MZN", "MPESA", "PENDING", "TXN-1", null);
        Order o = new Order(10L, 5L, List.of(), "addr", null, null, "PENDING", 1000L, null);
        when(paymentRepository.findByTransactionId("TXN-1")).thenReturn(Optional.of(p));
        when(orderRepository.findById(10L)).thenReturn(Optional.of(o));

        service.processCallback("TXN-1", "REF-X", 1000L, true, "MPESA");

        assertEquals("PAID", o.getStatus());
        verify(orderRepository).save(o);
        verify(paymentRepository).save(p);
        verify(deliveryService).createDeliveryWithGeo(
                eq(10L), anyString(), any(), any(), any(), any(), eq("PLATFORM_INTERNAL"));
    }
}
