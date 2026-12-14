package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.Delivery;
import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.port.input.UpdateDeliveryStatusUseCase;
import com.progtech.backend.core.port.output.DeliveryRepositoryPort;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.port.output.UserRepositoryPort;
import com.progtech.backend.core.service.DeliveryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final UpdateDeliveryStatusUseCase updateDeliveryStatusUseCase;
    private final DeliveryService deliveryService;
    private final DeliveryRepositoryPort deliveryRepository;
    private final OrderRepositoryPort orderRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;

    public DeliveryController(UpdateDeliveryStatusUseCase updateDeliveryStatusUseCase,
                              DeliveryService deliveryService,
                              DeliveryRepositoryPort deliveryRepository,
                              OrderRepositoryPort orderRepositoryPort,
                              UserRepositoryPort userRepositoryPort) {
        this.updateDeliveryStatusUseCase = updateDeliveryStatusUseCase;
        this.deliveryService = deliveryService;
        this.deliveryRepository = deliveryRepository;
        this.orderRepositoryPort = orderRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
    }

    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('DELIVERY', 'ADMIN')")
    public ResponseEntity<List<DeliveryResponseDTO>> listAvailable(
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(defaultValue = "10") Double radiusKm) {
        List<Delivery> deliveries;
        if (lat != null && lng != null) {
            deliveries = deliveryService.findNearbyDeliveries(lat, lng, radiusKm);
        } else {
            deliveries = deliveryRepository.findByStatus(Delivery.Status.AWAITING_COURIER);
        }
        return ResponseEntity.ok(deliveries.stream().map(DeliveryResponseDTO::fromDomain).collect(Collectors.toList()));
    }

    @GetMapping("/my-routes")
    @PreAuthorize("hasAnyRole('DELIVERY', 'ADMIN')")
    public ResponseEntity<List<DeliveryResponseDTO>> listMyRoutes(Authentication auth) {
        User courier = userRepositoryPort.findUserByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Estafeta não encontrado"));
        List<Delivery> active = deliveryRepository.findByCourierId(courier.getId()).stream()
                .filter(d -> d.getStatus() == Delivery.Status.DISPATCHED)
                .collect(Collectors.toList());
        return ResponseEntity.ok(active.stream().map(DeliveryResponseDTO::fromDomain).collect(Collectors.toList()));
    }

    @GetMapping("/history")
    @PreAuthorize("hasAnyRole('DELIVERY', 'ADMIN')")
    public ResponseEntity<List<DeliveryResponseDTO>> listHistory(Authentication auth) {
        User courier = userRepositoryPort.findUserByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Estafeta não encontrado"));
        List<Delivery> history = deliveryRepository.findByCourierId(courier.getId()).stream()
                .filter(d -> d.getStatus() == Delivery.Status.DELIVERED
                        || d.getStatus() == Delivery.Status.CANCELLED)
                .collect(Collectors.toList());
        return ResponseEntity.ok(history.stream().map(DeliveryResponseDTO::fromDomain).collect(Collectors.toList()));
    }

    /**
     * Métricas de ganhos do estafeta (SÓ Delivery e apenas após confirmação da encomenda pelo utilizador).
     */
    @GetMapping("/metrics")
    @PreAuthorize("hasAnyRole('DELIVERY', 'ADMIN')")
    public ResponseEntity<DeliveryMetricsDTO> getMetrics(Authentication auth) {
        User courier = userRepositoryPort.findUserByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Estafeta não encontrado"));

        List<Delivery> mine = deliveryRepository.findByCourierId(courier.getId());

        List<Delivery> confirmedDeliveries = mine.stream()
                .filter(d -> d.getStatus() == Delivery.Status.DELIVERED && isOrderConfirmed(d))
                .collect(Collectors.toList());

        long totalEarnedCents = confirmedDeliveries.stream()
                .mapToLong(Delivery::getCourierEarningsCents)
                .sum();

        LocalDate today = LocalDate.now();
        long todayEarnedCents = confirmedDeliveries.stream()
                .filter(d -> d.getDeliveredAt() != null
                        && d.getDeliveredAt().atZone(ZoneId.systemDefault()).toLocalDate().equals(today))
                .mapToLong(Delivery::getCourierEarningsCents)
                .sum();

        long pendingCents = mine.stream()
                .filter(d -> d.getStatus() == Delivery.Status.DISPATCHED
                        || (d.getStatus() == Delivery.Status.DELIVERED && !isOrderConfirmed(d)))
                .mapToLong(Delivery::getCourierEarningsCents)
                .sum();

        long completedCount = confirmedDeliveries.size();

        return ResponseEntity.ok(new DeliveryMetricsDTO(
                totalEarnedCents, todayEarnedCents, pendingCents, completedCount));
    }

    @GetMapping("/wallet")
    @PreAuthorize("hasAnyRole('DELIVERY', 'ADMIN')")
    public ResponseEntity<DeliveryWalletDTO> getWallet(Authentication auth) {
        User courier = userRepositoryPort.findUserByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Estafeta não encontrado"));

        List<Delivery> mine = deliveryRepository.findByCourierId(courier.getId());

        List<Delivery> confirmedDeliveries = mine.stream()
                .filter(d -> d.getStatus() == Delivery.Status.DELIVERED && isOrderConfirmed(d))
                .collect(Collectors.toList());

        long availableCents = confirmedDeliveries.stream()
                .mapToLong(Delivery::getCourierEarningsCents)
                .sum();

        long pendingCents = mine.stream()
                .filter(d -> d.getStatus() == Delivery.Status.DISPATCHED
                        || (d.getStatus() == Delivery.Status.DELIVERED && !isOrderConfirmed(d)))
                .mapToLong(Delivery::getCourierEarningsCents)
                .sum();

        List<DeliveryTransactionDTO> transactions = confirmedDeliveries.stream()
                .sorted((a, b) -> {
                    if (a.getDeliveredAt() == null) return 1;
                    if (b.getDeliveredAt() == null) return -1;
                    return b.getDeliveredAt().compareTo(a.getDeliveredAt());
                })
                .map(DeliveryTransactionDTO::fromDomain)
                .collect(Collectors.toList());

        return ResponseEntity.ok(new DeliveryWalletDTO(
                availableCents,
                pendingCents,
                availableCents + pendingCents,
                transactions
        ));
    }

    private boolean isOrderConfirmed(Delivery delivery) {
        if (delivery.getOrderId() == null) return false;
        return orderRepositoryPort.findById(delivery.getOrderId())
                .map(Order::getStatus)
                .map(status -> "CONFIRMED".equalsIgnoreCase(status))
                .orElse(false);
    }

    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('DELIVERY', 'ADMIN')")
    public ResponseEntity<Void> assignCourier(@PathVariable Long id, Authentication auth) {
        User courier = userRepositoryPort.findUserByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Estafeta não encontrado"));
        updateDeliveryStatusUseCase.updateStatus(
                new UpdateDeliveryStatusUseCase.UpdateStatusCommand(id, "DISPATCHED", courier.getId()));
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('DELIVERY', 'ADMIN')")
    public ResponseEntity<Void> completeDelivery(@PathVariable Long id) {
        updateDeliveryStatusUseCase.updateStatus(
                new UpdateDeliveryStatusUseCase.UpdateStatusCommand(id, "DELIVERED"));
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('DELIVERY', 'ADMIN', 'SELLER')")
    public ResponseEntity<Void> updateStatus(@PathVariable Long id, @RequestBody StatusUpdateRequest request) {
        updateDeliveryStatusUseCase.updateStatus(
                new UpdateDeliveryStatusUseCase.UpdateStatusCommand(id, request.status()));
        return ResponseEntity.ok().build();
    }

    // --- DTOs ---

    public record StatusUpdateRequest(String status) {}

    public record DeliveryResponseDTO(
            Long id, Long orderId, Long courierId, String deliveryAddress,
            Double pickupLatitude, Double pickupLongitude,
            Double deliveryLatitude, Double deliveryLongitude,
            long shippingFeeCents, long courierEarningsCents,
            String status, String createdAt, String deliveredAt
    ) {
        public static DeliveryResponseDTO fromDomain(Delivery d) {
            return new DeliveryResponseDTO(
                    d.getId(), d.getOrderId(), d.getCourierId(), d.getDeliveryAddress(),
                    d.getPickupLatitude(), d.getPickupLongitude(),
                    d.getDeliveryLatitude(), d.getDeliveryLongitude(),
                    d.getShippingFeeCents(), d.getCourierEarningsCents(),
                    d.getStatus().name(),
                    d.getCreatedAt() != null ? d.getCreatedAt().toString() : null,
                    d.getDeliveredAt() != null ? d.getDeliveredAt().toString() : null
            );
        }
    }

    public record DeliveryMetricsDTO(
            long totalEarnedCents,
            long todayEarnedCents,
            long pendingCents,
            long completedCount
    ) {}

    public record DeliveryWalletDTO(
            long availableCents,
            long pendingCents,
            long totalCents,
            List<DeliveryTransactionDTO> transactions
    ) {}

    public record DeliveryTransactionDTO(
            Long deliveryId,
            Long orderId,
            String deliveryAddress,
            long earningsCents,
            String deliveredAt
    ) {
        public static DeliveryTransactionDTO fromDomain(Delivery d) {
            return new DeliveryTransactionDTO(
                    d.getId(),
                    d.getOrderId(),
                    d.getDeliveryAddress(),
                    d.getCourierEarningsCents(),
                    d.getDeliveredAt() != null ? d.getDeliveredAt().toString() : null
            );
        }
    }
}
