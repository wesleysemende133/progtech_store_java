package com.progtech.backend.core.port.input;

public interface UpdateDeliveryStatusUseCase {

    /**
     * Comando de atualização de estado.
     * - courierId é opcional (só usado no DISPATCHED para associar o estafeta).
     * - O construtor de 2 args mantém compatibilidade com chamadas antigas.
     */
    record UpdateStatusCommand(
            Long deliveryId,
            String newStatus,  // DISPATCHED, DELIVERED ou CANCELLED
            Long courierId     // opcional (null quando não aplicável)
    ) {
        // Compatibilidade: chamadas antigas com 2 args
        public UpdateStatusCommand(Long deliveryId, String newStatus) {
            this(deliveryId, newStatus, null);
        }
    }

    void updateStatus(UpdateStatusCommand command);
}
