package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.Delivery;
import com.progtech.backend.core.domain.LedgerAccount;
import com.progtech.backend.core.domain.LedgerEntry;
import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.domain.WalletBalance;
import com.progtech.backend.core.port.input.LedgerUseCase;
import com.progtech.backend.core.port.input.UpdateDeliveryStatusUseCase;
import com.progtech.backend.core.port.output.DeliveryRepositoryPort;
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
    private final UserRepositoryPort userRepositoryPort;
    private final LedgerUseCase ledgerUseCase;

    public DeliveryController(UpdateDeliveryStatusUseCase updateDeliveryStatusUseCase,
                              DeliveryService deliveryService,
                              DeliveryRepositoryPort deliveryRepository,
                              UserRepositoryPort userRepositoryPort,
                              LedgerUseCase ledgerUseCase) {
        this.updateDeliveryStatusUseCase = updateDeliveryStatusUseCase;
        this.deliveryService = deliveryService;
        this.deliveryRepository = deliveryRepository;
        this.userRepositoryPort = userRepositoryPort;
        this.ledgerUseCase = ledgerUseCase;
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
        return ResponseEntity.ok(
                deliveryRepository.findByCourierIdAndStatus(courier.getId(), Delivery.Status.DISPATCHED)
                        .stream().map(DeliveryResponseDTO::fromDomain).collect(Collectors.toList()));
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

    @GetMapping("/metrics")
    @PreAuthorize("hasAnyRole('DELIVERY', 'ADMIN')")
    public ResponseEntity<DeliveryMetricsDTO> getMetrics(Authentication auth) {
        User courier = userRepositoryPort.findUserByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Estafeta não encontrado"));

        List<Delivery> mine = deliveryRepository.findByCourierId(courier.getId());

        long totalEarnedCents = mine.stream()
                .filter(d -> d.getStatus() == Delivery.Status.DELIVERED)
                .mapToLong(Delivery::getCourierEarningsCents)
                .sum();

        LocalDate today = LocalDate.now();
        long todayEarnedCents = mine.stream()
                .filter(d -> d.getStatus() == Delivery.Status.DELIVERED
                        && d.getDeliveredAt() != null
                        && d.getDeliveredAt().atZone(ZoneId.systemDefault()).toLocalDate().equals(today))
                .mapToLong(Delivery::getCourierEarningsCents)
                .sum();

        long pendingCents = mine.stream()
                .filter(d -> d.getStatus() == Delivery.Status.DISPATCHED)
                .mapToLong(Delivery::getCourierEarningsCents)
                .sum();

        long completedCount = mine.stream()
                .filter(d -> d.getStatus() == Delivery.Status.DELIVERED)
                .count();

        return ResponseEntity.ok(new DeliveryMetricsDTO(
                totalEarnedCents, todayEarnedCents, pendingCents, completedCount));
    }

    @GetMapping("/wallet")
    @PreAuthorize("hasAnyRole('DELIVERY', 'ADMIN')")
    public ResponseEntity<DeliveryWalletDTO> getWallet(Authentication auth) {
        User courier = userRepositoryPort.findUserByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Estafeta não encontrado"));

        long rawPayableCents = ledgerUseCase.getCourierPayableCents(courier.getId());
        WalletBalance walletBalance = WalletBalance.fromPayableLedgerCents(rawPayableCents);
        long availableCents = walletBalance.getAvailableToWithdrawCents();

        List<LedgerEntry> history = ledgerUseCase.getAccountHistory(
                LedgerAccount.courierPayable(courier.getId()));

        var settledOrderIds = history.stream()
                .filter(LedgerEntry::isCredit)
                .map(LedgerEntry::getOrderId)
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toSet());

        long pendingCents = deliveryRepository.findByCourierId(courier.getId()).stream()
                .filter(d -> d.getStatus() != Delivery.Status.CANCELLED)
                .filter(d -> d.getOrderId() == null || !settledOrderIds.contains(d.getOrderId()))
                .mapToLong(Delivery::getCourierEarningsCents)
                .sum();

        long totalCents = availableCents + pendingCents;

        List<DeliveryTransactionDTO> transactions = history.stream()
                .filter(LedgerEntry::isCredit)
                .map(e -> new DeliveryTransactionDTO(
                        e.getId(),
                        e.getOrderId(),
                        e.getDescription(),
                        Math.abs(e.getAmountCents()),
                        e.getCreatedAt().toString()
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(new DeliveryWalletDTO(
                availableCents,
                pendingCents,
                totalCents,
                transactions
        ));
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
    ) {}
}
