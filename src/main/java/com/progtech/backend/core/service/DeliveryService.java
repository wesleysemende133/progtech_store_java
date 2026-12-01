package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Delivery;
import com.progtech.backend.core.domain.DomainException;
import com.progtech.backend.core.port.input.UpdateDeliveryStatusUseCase;
import com.progtech.backend.core.port.output.DeliveryRepositoryPort;

public class DeliveryService implements UpdateDeliveryStatusUseCase {

    private final DeliveryRepositoryPort deliveryRepository;

    public DeliveryService(DeliveryRepositoryPort deliveryRepository) {
        this.deliveryRepository = deliveryRepository;
    }

    @Override
    public void updateStatus(UpdateStatusCommand command) {
        Delivery delivery = deliveryRepository.findById(command.deliveryId())
                .orElseThrow(() -> new DomainException("Entrega não encontrada com ID: " + command.deliveryId()));

        if ("DISPATCHED".equalsIgnoreCase(command.newStatus())) {
            delivery.dispatch();
        } else if ("DELIVERED".equalsIgnoreCase(command.newStatus())) {
            delivery.deliver();
        } else {
            throw new DomainException("Estado de entrega inválido: " + command.newStatus());
        }

        deliveryRepository.save(delivery);
    }
}