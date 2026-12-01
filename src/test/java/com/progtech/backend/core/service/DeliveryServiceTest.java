package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Delivery;
import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.port.input.UpdateDeliveryStatusUseCase;
import com.progtech.backend.core.port.output.DeliveryRepositoryPort;
import com.progtech.backend.core.port.output.DeliveryStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class DeliveryServiceTest {

    private DeliveryRepositoryPort deliveryRepositoryPort;
    private DeliveryStrategy deliveryStrategy;
    private DeliveryService deliveryService;

    @BeforeEach
    void setUp() {
        deliveryRepositoryPort = mock(DeliveryRepositoryPort.class);
        deliveryStrategy = mock(DeliveryStrategy.class);

        when(deliveryStrategy.calculateFee(anyString())).thenReturn(15000L);

        DeliveryContextService deliveryContextService = new DeliveryContextService(
                Map.of("storeInternalDelivery", deliveryStrategy)
        );

        deliveryService = new DeliveryService(deliveryRepositoryPort, deliveryContextService);
    }

    @Test
    void shouldDispatchDeliverySuccessfully() {
        // Given (com coordenadas de recolha e destino preenchidas)
        Delivery delivery = new Delivery(
                1L, 
                100L, 
                "Av. Julius Nyerere, Maputo", 
                -25.9692, 
                32.5732, 
                -25.9553, 
                32.5892, 
                20000L, 
                "PENDING", 
                Instant.now()
        );
        
        when(deliveryRepositoryPort.findById(1L)).thenReturn(Optional.of(delivery));
        when(deliveryRepositoryPort.save(any(Delivery.class))).thenAnswer(inv -> inv.getArgument(0));

        var command = new UpdateDeliveryStatusUseCase.UpdateStatusCommand(1L, "DISPATCHED");

        // When
        deliveryService.updateStatus(command);

        // Then
        assertEquals("DISPATCHED", delivery.getStatus());
        verify(deliveryRepositoryPort, times(1)).save(delivery);
    }

    @Test
    void shouldThrowExceptionWhenMarkingDeliveredWithoutDispatch() {
        // Given (com coordenadas de recolha e destino preenchidas)
        Delivery delivery = new Delivery(
                1L, 
                100L, 
                "Av. Julius Nyerere, Maputo", 
                -25.9692, 
                32.5732, 
                -25.9553, 
                32.5892, 
                20000L, 
                "PENDING", 
                Instant.now()
        );
        
        when(deliveryRepositoryPort.findById(1L)).thenReturn(Optional.of(delivery));

        var command = new UpdateDeliveryStatusUseCase.UpdateStatusCommand(1L, "DELIVERED");

        // When & Then
        DomainException exception = assertThrows(
            DomainException.class,
            () -> deliveryService.updateStatus(command)
        );

        assertEquals("Apenas entregas despachadas podem ser marcadas como entregues.", exception.getMessage());
        verify(deliveryRepositoryPort, never()).save(any(Delivery.class));
    }
}