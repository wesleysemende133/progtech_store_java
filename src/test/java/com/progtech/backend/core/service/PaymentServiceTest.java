package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Payment;
import com.progtech.backend.core.port.input.ProcessPaymentUseCase;
import com.progtech.backend.core.port.output.PaymentGatewayPort;
import com.progtech.backend.core.port.output.PaymentRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PaymentServiceTest {

    private PaymentRepositoryPort paymentRepositoryPort;
    private PaymentGatewayPort mpesaGatewayPort;
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        paymentRepositoryPort = mock(PaymentRepositoryPort.class);
        mpesaGatewayPort = mock(PaymentGatewayPort.class);

        // Configurar o mock do gateway para suportar "MPESA"
        when(mpesaGatewayPort.supports("MPESA")).thenReturn(true);
        when(mpesaGatewayPort.process(any(Payment.class), eq("841234567"))).thenReturn(true);

        // Criar o serviço injetando a lista de gateways
        paymentService = new PaymentService(paymentRepositoryPort, List.of(mpesaGatewayPort));
    }

    @Test
    void shouldProcessPaymentSuccessfullyWithMpesa() {
        // Given
        var command = new ProcessPaymentUseCase.ProcessPaymentCommand(
            100L, 150000L, "MPESA", "841234567"
        );

        when(paymentRepositoryPort.save(any(Payment.class)))
            .thenAnswer(invocation -> {
                Payment p = invocation.getArgument(0);
                // Simula atribuição de ID na base de dados se for null
                return new Payment(
                    1L, p.getOrderId(), p.getAmountCents(), p.getCurrency(),
                    p.getPaymentMethod(), p.getStatus(), p.getTransactionId(), p.getCreatedAt()
                );
            });

        // When
        Payment processedPayment = paymentService.process(command);

        // Then
        assertNotNull(processedPayment);
        assertEquals("SUCCESS", processedPayment.getStatus());
        assertEquals("MZN", processedPayment.getCurrency());
        assertEquals(150000L, processedPayment.getAmountCents());
        assertNotNull(processedPayment.getTransactionId());
        verify(paymentRepositoryPort, times(2)).save(any(Payment.class));
    }

    @Test
    void shouldFailWhenPaymentMethodIsNotSupported() {
        // Given
        var command = new ProcessPaymentUseCase.ProcessPaymentCommand(
            100L, 50000L, "INVALID_METHOD", "821234567"
        );

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> paymentService.process(command)
        );

        assertTrue(exception.getMessage().contains("Método de pagamento não suportado"));
        verify(paymentRepositoryPort, never()).save(any(Payment.class));
    }
}