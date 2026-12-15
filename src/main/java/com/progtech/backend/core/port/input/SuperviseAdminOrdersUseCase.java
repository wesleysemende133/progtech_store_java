package com.progtech.backend.core.port.input;

import java.time.OffsetDateTime;
import java.util.List;

public interface SuperviseAdminOrdersUseCase {

    record AdminOrderView(
            Long id,
            Long customerId,
            String status,
            String payoutEligibility, // "ELIGIBLE_CONFIRMED", "HELD_IN_PROGRESS", "NOT_APPLICABLE"
            String deliveryAddress,
            Double deliveryLatitude,
            Double deliveryLongitude,
            long totalAmountCents,
            long platformFeeCents,
            String currency,
            OffsetDateTime createdAt
    ) {}

    record PayoutOverview(
            String currency,
            double platformFeePercent,
            long confirmedOrdersCount,
            long heldOrdersCount,
            long confirmedGrossCents,
            long heldGrossCents,
            long confirmedPlatformFeeCents,
            long heldPlatformFeeCents,
            List<AdminOrderView> orders
    ) {}

    List<AdminOrderView> listOrders(String statusFilter, Long customerId);

    AdminOrderView getOrderById(Long orderId);

    PayoutOverview getPayoutOverview(String statusFilter);

    AdminOrderView cancelOrderAdministratively(Long orderId);
}