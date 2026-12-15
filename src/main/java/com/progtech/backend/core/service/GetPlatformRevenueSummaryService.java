package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.port.input.GetPlatformRevenueSummaryUseCase;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;

@Service
public class GetPlatformRevenueSummaryService implements GetPlatformRevenueSummaryUseCase {

    private static final Set<String> PENDING_STATUSES = Set.of("PAID", "OUT_FOR_DELIVERY", "DELIVERED");

    private final OrderRepositoryPort orderRepository;
    private final double platformFeePercent;

    public GetPlatformRevenueSummaryService(
            OrderRepositoryPort orderRepository,
            @Value("${app.platform.fee-percent:10.0}") double platformFeePercent
    ) {
        this.orderRepository = orderRepository;
        this.platformFeePercent = platformFeePercent;
    }

    @Override
    public RevenueSummary getSummary(OffsetDateTime from, OffsetDateTime to) {
        List<Order> orders = orderRepository.findAll().stream()
                .filter(order -> matchesDateRange(order, from, to))
                .toList();

        long confirmedRevenueCents = 0L;
        long pendingRevenueCents = 0L;
        long grossConfirmedVolumeCents = 0L;
        long grossPendingVolumeCents = 0L;
        long confirmedOrdersCount = 0L;
        long pendingOrdersCount = 0L;

        for (Order order : orders) {
            String status = order.getStatus() != null ? order.getStatus().toUpperCase() : "";
            long amount = order.getTotalAmountCents() != null ? order.getTotalAmountCents() : 0L;
            long fee = calculateFeeCents(amount);

            if ("CONFIRMED".equals(status)) {
                confirmedOrdersCount++;
                grossConfirmedVolumeCents += amount;
                confirmedRevenueCents += fee;
            } else if (PENDING_STATUSES.contains(status)) {
                pendingOrdersCount++;
                grossPendingVolumeCents += amount;
                pendingRevenueCents += fee;
            }
        }

        String currency = orders.stream()
                .map(Order::getCurrency)
                .filter(c -> c != null && !c.isBlank())
                .findFirst()
                .orElse("MZN");

        return new RevenueSummary(
                currency,
                platformFeePercent,
                confirmedRevenueCents,
                pendingRevenueCents,
                grossConfirmedVolumeCents,
                grossPendingVolumeCents,
                confirmedOrdersCount,
                pendingOrdersCount
        );
    }

    private boolean matchesDateRange(Order order, OffsetDateTime from, OffsetDateTime to) {
        OffsetDateTime createdAt = order.getCreatedAt();
        if (createdAt == null) {
            return from == null && to == null;
        }
        if (from != null && createdAt.isBefore(from)) {
            return false;
        }
        if (to != null && createdAt.isAfter(to)) {
            return false;
        }
        return true;
    }

    private long calculateFeeCents(long amountCents) {
        if (amountCents <= 0L || platformFeePercent <= 0.0) {
            return 0L;
        }
        BigDecimal gross = BigDecimal.valueOf(amountCents);
        BigDecimal rate = BigDecimal.valueOf(platformFeePercent)
                .divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP);
        return gross.multiply(rate).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }
}