package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.port.input.GetPlatformRevenueSummaryUseCase.RevenueSummary;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetPlatformRevenueSummaryServiceTest {

    @Mock
    private OrderRepositoryPort orderRepository;

    private GetPlatformRevenueSummaryService service;

    @BeforeEach
    void setUp() {
        service = new GetPlatformRevenueSummaryService(orderRepository, 10.0);
    }

    private Order buildOrder(Long id, String status, long totalAmountCents, OffsetDateTime createdAt) {
        return new Order(
                id,
                100L + id,
                List.of(),
                "Av. Julius Nyerere, Maputo",
                -25.9692,
                32.5732,
                status,
                totalAmountCents,
                createdAt
        );
    }

    @Test
    void shouldSeparateConfirmedAndPendingOrdersAndIgnorePendingOrCancelled() {
        OffsetDateTime baseTime = OffsetDateTime.of(2026, 12, 10, 12, 0, 0, 0, ZoneOffset.UTC);

        List<Order> orders = List.of(
                buildOrder(1L, "CONFIRMED", 100_000L, baseTime),
                buildOrder(2L, "confirmed", 50_000L, baseTime.plusHours(1)),
                buildOrder(3L, "PAID", 40_000L, baseTime.plusHours(2)),
                buildOrder(4L, "OUT_FOR_DELIVERY", 30_000L, baseTime.plusHours(3)),
                buildOrder(5L, "DELIVERED", 20_000L, baseTime.plusHours(4)),
                buildOrder(6L, "PENDING", 80_000L, baseTime.plusHours(5)),
                buildOrder(7L, "CANCELLED", 90_000L, baseTime.plusHours(6))
        );

        when(orderRepository.findAll()).thenReturn(orders);

        RevenueSummary summary = service.getSummary(null, null);

        assertEquals("MZN", summary.currency());
        assertEquals(10.0, summary.platformFeePercent());

        // Confirmadas: 100.000 + 50.000 = 150.000 cêntimos -> 10% = 15.000 cêntimos
        assertEquals(2L, summary.confirmedOrdersCount());
        assertEquals(150_000L, summary.grossConfirmedVolumeCents());
        assertEquals(15_000L, summary.confirmedRevenueCents());

        // Pendentes (PAID + OUT_FOR_DELIVERY + DELIVERED): 40.000 + 30.000 + 20.000 = 90.000 -> 10% = 9.000
        assertEquals(3L, summary.pendingOrdersCount());
        assertEquals(90_000L, summary.grossPendingVolumeCents());
        assertEquals(9_000L, summary.pendingRevenueCents());
    }

    @Test
    void shouldRoundFeeCentsUsingHalfUp() {
        GetPlatformRevenueSummaryService halfUpService = new GetPlatformRevenueSummaryService(orderRepository, 12.5);
        OffsetDateTime now = OffsetDateTime.of(2026, 12, 14, 10, 0, 0, 0, ZoneOffset.UTC);

        // 25 cêntimos * 12.5% = 3.125 -> 3 cêntimos; 15 cêntimos * 12.5% = 1.875 -> 2 cêntimos
        when(orderRepository.findAll()).thenReturn(List.of(
                buildOrder(1L, "CONFIRMED", 25L, now),
                buildOrder(2L, "DELIVERED", 15L, now)
        ));

        RevenueSummary summary = halfUpService.getSummary(null, null);

        assertEquals(3L, summary.confirmedRevenueCents());
        assertEquals(2L, summary.pendingRevenueCents());
    }

    @Test
    void shouldReturnZeroFeesWhenFeePercentIsZero() {
        GetPlatformRevenueSummaryService zeroFeeService = new GetPlatformRevenueSummaryService(orderRepository, 0.0);
        OffsetDateTime now = OffsetDateTime.of(2026, 12, 14, 10, 0, 0, 0, ZoneOffset.UTC);

        when(orderRepository.findAll()).thenReturn(List.of(
                buildOrder(1L, "CONFIRMED", 250_000L, now),
                buildOrder(2L, "PAID", 120_000L, now)
        ));

        RevenueSummary summary = zeroFeeService.getSummary(null, null);

        assertEquals(250_000L, summary.grossConfirmedVolumeCents());
        assertEquals(0L, summary.confirmedRevenueCents());
        assertEquals(120_000L, summary.grossPendingVolumeCents());
        assertEquals(0L, summary.pendingRevenueCents());
    }

    @Test
    void shouldFilterOrdersByFromAndToDateRange() {
        OffsetDateTime t1 = OffsetDateTime.of(2026, 12, 1, 8, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime t2 = OffsetDateTime.of(2026, 12, 10, 12, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime t3 = OffsetDateTime.of(2026, 12, 20, 18, 0, 0, 0, ZoneOffset.UTC);

        when(orderRepository.findAll()).thenReturn(List.of(
                buildOrder(1L, "CONFIRMED", 10_000L, t1),
                buildOrder(2L, "CONFIRMED", 50_000L, t2),
                buildOrder(3L, "PAID", 20_000L, t2),
                buildOrder(4L, "CONFIRMED", 80_000L, t3)
        ));

        OffsetDateTime from = OffsetDateTime.of(2026, 12, 5, 0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime to = OffsetDateTime.of(2026, 12, 15, 23, 59, 59, 0, ZoneOffset.UTC);

        RevenueSummary summary = service.getSummary(from, to);

        assertEquals(1L, summary.confirmedOrdersCount());
        assertEquals(50_000L, summary.grossConfirmedVolumeCents());
        assertEquals(5_000L, summary.confirmedRevenueCents());

        assertEquals(1L, summary.pendingOrdersCount());
        assertEquals(20_000L, summary.grossPendingVolumeCents());
        assertEquals(2_000L, summary.pendingRevenueCents());
    }
}