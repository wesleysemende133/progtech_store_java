package com.progtech.backend.core.port.input;

public interface UpdateDeliveryStatusUseCase {
    
    record UpdateStatusCommand(
        Long deliveryId,
        String newStatus // DISPATCHED ou DELIVERED
    ) {}

    void updateStatus(UpdateStatusCommand command);
}