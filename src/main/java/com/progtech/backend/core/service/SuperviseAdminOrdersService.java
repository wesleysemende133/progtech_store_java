package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.port.input.SuperviseAdminOrdersUseCase;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class SuperviseAdminOrdersService implements SuperviseAdminOrdersUseCase {

    private static final Set<String> HELD_STATUSES = Set.of("PAID", "OUT_FOR_DELIVERY", "DELIVERED");

    private final OrderRepositoryPort orderRepository;
    private final double platformFeePercent;

    public SuperviseAdminOrdersService(
            OrderRepositoryPort orderRepository,
            @Value("${app.platform.fee-percent:10.0}") double platformFeePercent
    ) {
        this.orderRepository = orderRepository;
        this.platformFeePercent = platformFeePercent;
    }

    @Override
    public List<AdminOrderView> listOrders(String statusFilter, Long customerId) {
        String normalizedStatus = (statusFilter != null && !statusFilter.isBlank())
                ? statusFilter.trim().toUpperCase(Locale.ROOT)
                : null;

        return orderRepository.findAll().stream()
                .filter(order -> normalizedStatus == null || normalizedStatus.equalsIgnoreCase(order.getStatus()))
                .filter(order -> customerId == null || (order.getCustomerId() != null && customerId.equals(order.getCustomerId())))
                .map(this::toOrderView)
                .toList();
    }

    @Override
    public AdminOrderView getOrderById(Long orderId) {
        Order order = findOrderOrThrow(orderId);
        return toOrderView(order);
    }

    @Override
    public PayoutOverview getPayoutOverview(String statusFilter) {
        List<Order> allOrders = orderRepository.findAll();

        long confirmedCount = 0L;
        long heldCount = 0L;
        long confirmedGross = 0L;
        long heldGross = 0L;
        long confirmedFee = 0L;
        long heldFee = 0L;

        for (Order order : allOrders) {
            String status = order.getStatus() != null ? order.getStatus().toUpperCase(Locale.ROOT) : "";
            long amount = order.getTotalAmountCents() != null ? order.getTotalAmountCents() : 0L;
            long fee = calculateFeeCents(amount);

            if ("CONFIRMED".equals(status)) {
                confirmedCount++;
                confirmedGross += amount;
                confirmedFee += fee;
            } else if (HELD_STATUSES.contains(status)) {
                heldCount++;
                heldGross += amount;
                heldFee += fee;
            }
        }

        List<AdminOrderView> filteredOrders = listOrders(statusFilter, null);
        String currency = allOrders.stream()
                .map(Order::getCurrency)
                .filter(c -> c != null && !c.isBlank())
                .findFirst()
                .orElse("MZN");

        return new PayoutOverview(
                currency,
                platformFeePercent,
                confirmedCount,
                heldCount,
                confirmedGross,
                heldGross,
                confirmedFee,
                heldFee,
                filteredOrders
        );
    }

    @Override
    public AdminOrderView cancelOrderAdministratively(Long orderId) {
        Order order = findOrderOrThrow(orderId);
        String status = order.getStatus() != null ? order.getStatus().toUpperCase(Locale.ROOT) : "";

        if ("CONFIRMED".equals(status)) {
            throw new DomainException("Não é possível cancelar administrativamente uma encomenda já confirmada.");
        }

        order.cancel();
        Order saved = orderRepository.save(order);
        return toOrderView(saved);
    }

    private Order findOrderOrThrow(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new DomainException("Encomenda não encontrada: " + orderId));
    }

    private AdminOrderView toOrderView(Order order) {
        String status = order.getStatus() != null ? order.getStatus().toUpperCase(Locale.ROOT) : "PENDING";
        long amount = order.getTotalAmountCents() != null ? order.getTotalAmountCents() : 0L;
        long fee = calculateFeeCents(amount);

        String eligibility;
        if ("CONFIRMED".equals(status)) {
            eligibility = "ELIGIBLE_CONFIRMED";
        } else if (HELD_STATUSES.contains(status)) {
            eligibility = "HELD_IN_PROGRESS";
        } else {
            eligibility = "NOT_APPLICABLE";
        }

        return new AdminOrderView(
                order.getId(),
                order.getCustomerId(),
                status,
                eligibility,
                order.getDeliveryAddress(),
                order.getDeliveryLatitude(),
                order.getDeliveryLongitude(),
                amount,
                fee,
                order.getCurrency() != null ? order.getCurrency() : "MZN",
                order.getCreatedAt()
        );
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
