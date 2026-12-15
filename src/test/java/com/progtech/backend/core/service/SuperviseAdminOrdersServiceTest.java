package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.port.input.SuperviseAdminOrdersUseCase.AdminOrderView;
import com.progtech.backend.core.port.input.SuperviseAdminOrdersUseCase.PayoutOverview;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SuperviseAdminOrdersServiceTest {

    @Mock
    private OrderRepositoryPort orderRepository;

    private SuperviseAdminOrdersService service;

    private Order confirmedOrder;
    private Order deliveredOrder;
    private Order pendingOrder;

    @BeforeEach
    void setUp() {
        service = new SuperviseAdminOrdersService(orderRepository, 10.0);
        OffsetDateTime now = OffsetDateTime.of(2026, 12, 14, 15, 0, 0, 0, ZoneOffset.UTC);

        confirmedOrder = new Order(1L, 10L, List.of(), "Matola", -25.96, 32.46, "CONFIRMED", 100_000L, now);
        deliveredOrder = new Order(2L, 20L, List.of(), "Maputo", -25.97, 32.57, "DELIVERED", 50_000L, now);
        pendingOrder = new Order(3L, 10L, List.of(), "Marracuene", -25.73, 32.68, "PENDING", 25_000L, now);
    }

    @Test
    void shouldFilterOrdersByStatusAndCustomerId() {
        when(orderRepository.findAll()).thenReturn(List.of(confirmedOrder, deliveredOrder, pendingOrder));

        List<AdminOrderView> filtered = service.listOrders("PENDING", 10L);

        assertEquals(1, filtered.size());
        assertEquals(3L, filtered.get(0).id());
        assertEquals("NOT_APPLICABLE", filtered.get(0).payoutEligibility());
    }

    @Test
    void shouldSeparateConfirmedAndHeldAmountsInPayoutOverview() {
        when(orderRepository.findAll()).thenReturn(List.of(confirmedOrder, deliveredOrder, pendingOrder));

        PayoutOverview overview = service.getPayoutOverview(null);

        assertEquals(1L, overview.confirmedOrdersCount());
        assertEquals(100_000L, overview.confirmedGrossCents());
        assertEquals(10_000L, overview.confirmedPlatformFeeCents());

        assertEquals(1L, overview.heldOrdersCount());
        assertEquals(50_000L, overview.heldGrossCents());
        assertEquals(5_000L, overview.heldPlatformFeeCents());
    }

    @Test
    void shouldPreventCancellingConfirmedOrder() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(confirmedOrder));

        assertThrows(DomainException.class, () -> service.cancelOrderAdministratively(1L));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldCancelNonConfirmedOrderAdministratively() {
        when(orderRepository.findById(3L)).thenReturn(Optional.of(pendingOrder));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        AdminOrderView cancelled = service.cancelOrderAdministratively(3L);

        assertEquals("CANCELLED", cancelled.status());
        verify(orderRepository).save(pendingOrder);
    }
}