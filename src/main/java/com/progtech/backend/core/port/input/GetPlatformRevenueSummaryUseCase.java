package com.progtech.backend.core.port.input;

import java.time.OffsetDateTime;

public interface GetPlatformRevenueSummaryUseCase {

    record RevenueSummary(
            String currency,
            double platformFeePercent,
            long confirmedRevenueCents,
            long pendingRevenueCents,
            long grossConfirmedVolumeCents,
            long grossPendingVolumeCents,
            long confirmedOrdersCount,
            long pendingOrdersCount
    ) {}

    RevenueSummary getSummary(OffsetDateTime from, OffsetDateTime to);
}