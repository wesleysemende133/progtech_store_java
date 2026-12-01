package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.port.input.UpdateDeliveryStatusUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final UpdateDeliveryStatusUseCase updateDeliveryStatusUseCase;

    public DeliveryController(UpdateDeliveryStatusUseCase updateDeliveryStatusUseCase) {
        this.updateDeliveryStatusUseCase = updateDeliveryStatusUseCase;
    }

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
}