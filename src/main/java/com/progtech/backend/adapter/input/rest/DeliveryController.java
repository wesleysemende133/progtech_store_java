package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.Delivery;
import com.progtech.backend.core.port.input.UpdateDeliveryStatusUseCase;
import com.progtech.backend.core.port.output.DeliveryRepositoryPort;
import com.progtech.backend.core.service.DeliveryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final UpdateDeliveryStatusUseCase updateDeliveryStatusUseCase;
    private final DeliveryService deliveryService;
    private final DeliveryRepositoryPort deliveryRepository;

    public DeliveryController(UpdateDeliveryStatusUseCase updateDeliveryStatusUseCase,
                              DeliveryService deliveryService,
                              DeliveryRepositoryPort deliveryRepository) {
        this.updateDeliveryStatusUseCase = updateDeliveryStatusUseCase;
        this.deliveryService = deliveryService;
        this.deliveryRepository = deliveryRepository;
    }

    // 1. Entregas disponíveis (filtradas por raio de 10 km)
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
            deliveries = deliveryRepository.findAll();
        }

        return ResponseEntity.ok(deliveries.stream()
                .map(DeliveryResponseDTO::fromDomain)
                .collect(Collectors.toList()));
    }

    // 2. Minhas rotas (DISPATCHED)
    @GetMapping("/my-routes")
    @PreAuthorize("hasAnyRole('DELIVERY', 'ADMIN')")
    public ResponseEntity<List<DeliveryResponseDTO>> listMyRoutes() {
        List<Delivery> deliveries = deliveryRepository.findAll().stream()
                .filter(d -> "DISPATCHED".equalsIgnoreCase(d.getStatus()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(deliveries.stream()
                .map(DeliveryResponseDTO::fromDomain)
                .collect(Collectors.toList()));
    }

    // 3. Histórico (DELIVERED / CANCELLED)
    @GetMapping("/history")
    @PreAuthorize("hasAnyRole('DELIVERY', 'ADMIN')")
    public ResponseEntity<List<DeliveryResponseDTO>> listHistory() {
        List<Delivery> deliveries = deliveryRepository.findAll().stream()
                .filter(d -> "DELIVERED".equalsIgnoreCase(d.getStatus())
                        || "CANCELLED".equalsIgnoreCase(d.getStatus()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(deliveries.stream()
                .map(DeliveryResponseDTO::fromDomain)
                .collect(Collectors.toList()));
    }

    // 4. Aceitar entrega (AWAITING_COURIER → DISPATCHED)
    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('DELIVERY', 'ADMIN')")
    public ResponseEntity<Void> assignCourier(@PathVariable Long id) {
        var command = new UpdateDeliveryStatusUseCase.UpdateStatusCommand(id, "DISPATCHED");
        updateDeliveryStatusUseCase.updateStatus(command);
        return ResponseEntity.ok().build();
    }

    // 5. Concluir entrega (DISPATCHED → DELIVERED)
    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('DELIVERY', 'ADMIN')")
    public ResponseEntity<Void> completeDelivery(@PathVariable Long id) {
        var command = new UpdateDeliveryStatusUseCase.UpdateStatusCommand(id, "DELIVERED");
        updateDeliveryStatusUseCase.updateStatus(command);
        return ResponseEntity.ok().build();
    }

    // 6. Endpoint genérico (mantido para compatibilidade)
    @GetMapping
    @PreAuthorize("hasAnyRole('DELIVERY', 'ADMIN')")
    public ResponseEntity<List<DeliveryResponseDTO>> listDeliveries(
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(defaultValue = "10") Double radiusKm) {

        List<Delivery> deliveries;
        if (lat != null && lng != null) {
            deliveries = deliveryService.findNearbyDeliveries(lat, lng, radiusKm);
        } else {
            deliveries = deliveryRepository.findAll();
        }

        return ResponseEntity.ok(deliveries.stream()
                .map(DeliveryResponseDTO::fromDomain)
                .collect(Collectors.toList()));
    }

    // 7. Endpoint legado de atualização de status
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('DELIVERY', 'ADMIN', 'SELLER')")
    public ResponseEntity<Void> updateStatus(
            @PathVariable Long id,
            @RequestBody StatusUpdateRequest request) {

        var command = new UpdateDeliveryStatusUseCase.UpdateStatusCommand(id, request.status());
        updateDeliveryStatusUseCase.updateStatus(command);
        return ResponseEntity.ok().build();
    }

    public record StatusUpdateRequest(String status) {}

    public record DeliveryResponseDTO(
            Long id,
            Long orderId,
            String deliveryAddress,
            Double pickupLatitude,
            Double pickupLongitude,
            Double deliveryLatitude,
            Double deliveryLongitude,
            long shippingFeeCents,
            String status,
            String createdAt
    ) {
        public static DeliveryResponseDTO fromDomain(Delivery delivery) {
            return new DeliveryResponseDTO(
                    delivery.getId(),
                    delivery.getOrderId(),
                    delivery.getDeliveryAddress(),
                    delivery.getPickupLatitude(),
                    delivery.getPickupLongitude(),
                    delivery.getDeliveryLatitude(),
                    delivery.getDeliveryLongitude(),
                    delivery.getShippingFeeCents(),
                    delivery.getStatus(),
                    delivery.getCreatedAt().toString()
            );
        }
    }
}
