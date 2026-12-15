package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Delivery;
import com.progtech.backend.core.domain.LedgerTransaction;
import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.OrderItem;
import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.input.LedgerUseCase;
import com.progtech.backend.core.port.input.UpdateDeliveryStatusUseCase;
import com.progtech.backend.core.port.output.DeliveryRepositoryPort;
import com.progtech.backend.core.port.output.DeliveryStrategy;
import com.progtech.backend.core.port.output.DistanceCalculator;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.port.output.ProductRepositoryPort;
import com.progtech.backend.core.service.strategy.GeoDistanceDeliveryStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DeliveryServiceTest {

    @Mock
    private DeliveryRepositoryPort deliveryRepository;

    @Mock
    private OrderRepositoryPort orderRepository;

    @Mock
    private DistanceCalculator distanceCalculator;

    @Mock
    private LedgerUseCase ledgerUseCase;

    @Mock
    private ProductRepositoryPort productRepository;

    private DeliveryService service;
    private GeoDistanceDeliveryStrategy geoStrategy;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        geoStrategy = new GeoDistanceDeliveryStrategy();

        Map<String, DeliveryStrategy> strategies = Map.of(
                "storeInternalDelivery", geoStrategy
        );
        DeliveryContextService contextService = new DeliveryContextService(strategies);

        service = new DeliveryService(
                deliveryRepository, orderRepository,
                contextService, distanceCalculator,
                ledgerUseCase, productRepository
        );
    }

    // ---------------------------------------------------------------------
    // createDeliveryWithGeo
    // ---------------------------------------------------------------------

    @Test
    void createDeliveryWithGeo_usesDistanceCalculatorWhenCoordinatesArePresent() {
        when(distanceCalculator.calculateDistance(anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(12.5);
        when(deliveryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Delivery delivery = service.createDeliveryWithGeo(
                1L, "Maputo", -25.9692, 32.5732, -25.9553, 32.5892, "STORE_INTERNAL"
        );

        assertNotNull(delivery);
        assertEquals(16250L, delivery.getShippingFeeCents());
        assertEquals(Delivery.Status.AWAITING_COURIER, delivery.getStatus());
        verify(distanceCalculator).calculateDistance(-25.9692, 32.5732, -25.9553, 32.5892);
        verify(deliveryRepository).save(delivery);
        verifyNoInteractions(orderRepository, ledgerUseCase, productRepository);
    }

    @Test
    void createDeliveryWithGeo_fallsBackToBaseFeeWhenCoordinatesAreMissing() {
        when(deliveryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Delivery delivery = service.createDeliveryWithGeo(
                1L, "Maputo", null, null, null, null, "STORE_INTERNAL"
        );

        assertNotNull(delivery);
        assertEquals(10000L, delivery.getShippingFeeCents());
        verifyNoInteractions(distanceCalculator, orderRepository, ledgerUseCase, productRepository);
    }

    // ---------------------------------------------------------------------
    // findNearbyDeliveries
    // ---------------------------------------------------------------------

    @Test
    void findNearbyDeliveries_filtersByRadius() {
        Delivery near = new Delivery(
                1L, 10L, "Near", null, null, -25.9700, 32.5700,
                10000L, Delivery.Status.AWAITING_COURIER, Instant.now()
        );
        Delivery far = new Delivery(
                2L, 11L, "Far", null, null, -26.5000, 32.5700,
                10000L, Delivery.Status.AWAITING_COURIER, Instant.now()
        );

        when(deliveryRepository.findByStatus(Delivery.Status.AWAITING_COURIER))
                .thenReturn(List.of(near, far));
        when(distanceCalculator.calculateDistance(anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(5.0, 50.0);

        List<Delivery> result = service.findNearbyDeliveries(-25.9692, 32.5732, 10.0);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
    }

    // ---------------------------------------------------------------------
    // updateStatus — DISPATCHED sem courierId (compatibilidade)
    // ---------------------------------------------------------------------

    @Test
    void updateStatus_dispatched_withoutCourierId_changesDeliveryStatus() {
        Delivery delivery = new Delivery(
                1L, 10L, "Maputo", null, null, -25.95, 32.58,
                10000L, Delivery.Status.AWAITING_COURIER, Instant.now()
        );
        when(deliveryRepository.findById(1L)).thenReturn(Optional.of(delivery));
        when(deliveryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.updateStatus(new UpdateDeliveryStatusUseCase.UpdateStatusCommand(1L, "DISPATCHED"));

        assertEquals(Delivery.Status.DISPATCHED, delivery.getStatus());
        assertNull(delivery.getCourierId());
        verify(deliveryRepository).save(delivery);
        verifyNoInteractions(orderRepository, ledgerUseCase, productRepository);
    }

    // ---------------------------------------------------------------------
    // updateStatus — DISPATCHED com courierId (novo)
    // ---------------------------------------------------------------------

    @Test
    void updateStatus_dispatched_withCourierId_assignsCourier() {
        Delivery delivery = new Delivery(
                1L, 10L, "Maputo", null, null, -25.95, 32.58,
                10000L, Delivery.Status.AWAITING_COURIER, Instant.now()
        );
        when(deliveryRepository.findById(1L)).thenReturn(Optional.of(delivery));
        when(deliveryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.updateStatus(new UpdateDeliveryStatusUseCase.UpdateStatusCommand(1L, "DISPATCHED", 42L));

        assertEquals(Delivery.Status.DISPATCHED, delivery.getStatus());
        assertEquals(42L, delivery.getCourierId());
        verify(deliveryRepository).save(delivery);
        verifyNoInteractions(orderRepository, ledgerUseCase, productRepository);
    }

    // ---------------------------------------------------------------------
    // updateStatus — DELIVERED (sem courier, sem items) → atualiza Order + deliveredAt
    // ---------------------------------------------------------------------

    @Test
    void updateStatus_delivered_updatesOrderAndSetsDeliveredAt() {
        Delivery delivery = new Delivery(
                1L, 10L, "Maputo", null, null, -25.95, 32.58,
                10000L, Delivery.Status.DISPATCHED, Instant.now()
        );
        Order order = new Order(
                10L, 5L, List.of(), "Maputo", null, null,
                "PAID", 10000L, OffsetDateTime.now()
        );

        when(deliveryRepository.findById(1L)).thenReturn(Optional.of(delivery));
        when(deliveryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.updateStatus(new UpdateDeliveryStatusUseCase.UpdateStatusCommand(1L, "DELIVERED"));

        assertEquals(Delivery.Status.DELIVERED, delivery.getStatus());
        assertNotNull(delivery.getDeliveredAt(), "deliveredAt deve ser definido em markAsDelivered");
        assertEquals("DELIVERED", order.getStatus());
        verify(deliveryRepository).save(delivery);
        verify(orderRepository).save(order);
        // sem courier e sem items → não credita o ledger
        verifyNoInteractions(ledgerUseCase);
    }

    // ---------------------------------------------------------------------
    // updateStatus — DELIVERED com courier → credita o estafeta no ledger
    // ---------------------------------------------------------------------

    @Test
    void updateStatus_delivered_withCourier_creditsCourierInLedger() {
        Delivery delivery = new Delivery(
                1L, 10L, 42L, "Maputo", null, null, -25.95, 32.58,
                10000L, 10000L, Delivery.Status.DISPATCHED, Instant.now(), null
        );
        Order order = new Order(
                10L, 5L, List.of(), "Maputo", null, null,
                "PAID", 10000L, OffsetDateTime.now()
        );

        when(deliveryRepository.findById(1L)).thenReturn(Optional.of(delivery));
        when(deliveryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.updateStatus(new UpdateDeliveryStatusUseCase.UpdateStatusCommand(1L, "DELIVERED"));

        assertEquals(Delivery.Status.DELIVERED, delivery.getStatus());
        assertEquals(42L, delivery.getCourierId());
        assertEquals("DELIVERED", order.getStatus());
        verify(ledgerUseCase).recordTransaction(any(LedgerTransaction.class));
    }

    // ---------------------------------------------------------------------
    // updateStatus — DELIVERED com seller → credita seller:payable
    // ---------------------------------------------------------------------

    @Test
    void updateStatus_delivered_withSeller_creditsSellerInLedger() {
        // Order com 1 item (produto 100, seller 7, 2x 5000 = 10000)
        OrderItem item = new OrderItem(1L, 100L, "Cimento", 5000L, 2);
        Order order = new Order(
                10L, 5L, List.of(item), "Maputo", null, null,
                "PAID", 10000L, OffsetDateTime.now()
        );

        // Delivery sem courier (não credita courier)
        Delivery delivery = new Delivery(
                1L, 10L, "Maputo", null, null, -25.95, 32.58,
                10000L, Delivery.Status.DISPATCHED, Instant.now()
        );

        Product product = new Product(
                100L, 7L, "Cimento", "desc", "construção",
                List.<String>of(), List.<String>of(), 5000L, "MZN", 10,
                -25.95, 32.58, Instant.now()
        );

        when(deliveryRepository.findById(1L)).thenReturn(Optional.of(delivery));
        when(deliveryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(productRepository.findById(100L)).thenReturn(Optional.of(product));

        service.updateStatus(new UpdateDeliveryStatusUseCase.UpdateStatusCommand(1L, "DELIVERED"));

        assertEquals(Delivery.Status.DELIVERED, delivery.getStatus());
        assertEquals("DELIVERED", order.getStatus());
        // Ledger chamado 1 vez (só o seller — sem courier)
        verify(ledgerUseCase, times(1)).recordTransaction(any(LedgerTransaction.class));
    }

    // ---------------------------------------------------------------------
    // updateStatus — DELIVERED sem courier e sem items → não credita
    // ---------------------------------------------------------------------

    @Test
    void updateStatus_delivered_withCourierZeroEarnings_doesNotCreditLedger() {
        Delivery delivery = new Delivery(
                1L, 10L, 42L, "Maputo", null, null, -25.95, 32.58,
                0L, 0L, Delivery.Status.DISPATCHED, Instant.now(), null
        );
        Order order = new Order(
                10L, 5L, List.of(), "Maputo", null, null,
                "PAID", 0L, OffsetDateTime.now()
        );

        when(deliveryRepository.findById(1L)).thenReturn(Optional.of(delivery));
        when(deliveryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.updateStatus(new UpdateDeliveryStatusUseCase.UpdateStatusCommand(1L, "DELIVERED"));

        assertEquals(Delivery.Status.DELIVERED, delivery.getStatus());
        verify(orderRepository).save(order);
        verifyNoInteractions(ledgerUseCase);
    }

    // ---------------------------------------------------------------------
    // updateStatus — ID inexistente
    // ---------------------------------------------------------------------

    @Test
    void updateStatus_throwsWhenDeliveryNotFound() {
        when(deliveryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.updateStatus(new UpdateDeliveryStatusUseCase.UpdateStatusCommand(99L, "DISPATCHED")));

        verifyNoInteractions(orderRepository, ledgerUseCase, productRepository);
    }
}
