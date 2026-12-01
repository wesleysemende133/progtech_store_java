package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Delivery;
import com.progtech.backend.core.port.input.UpdateDeliveryStatusUseCase;
import com.progtech.backend.core.port.output.DeliveryRepositoryPort;
import com.progtech.backend.core.port.output.DeliveryStrategy;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class DeliveryService implements UpdateDeliveryStatusUseCase {

    private final DeliveryRepositoryPort deliveryRepository;
    private final DeliveryContextService deliveryContextService;

    public DeliveryService(DeliveryRepositoryPort deliveryRepository, DeliveryContextService deliveryContextService) {
        this.deliveryRepository = deliveryRepository;
        this.deliveryContextService = deliveryContextService;
    }

    public Delivery createDelivery(Long orderId, String deliveryAddress, String providerType) {
        DeliveryStrategy strategy = deliveryContextService.getStrategy(providerType);
        
        // 1. Calcula o custo de envio em cêntimos (MZN)
        long shippingFeeCents = strategy.calculateFee(deliveryAddress);

        // 2. Cria a entidade de domínio da entrega
        Delivery delivery = new Delivery(
                null,
                orderId,
                deliveryAddress,
                shippingFeeCents,
                "PREPARING",
                Instant.now()
        );

        // 3. Dispara o despacho junto do provedor
        strategy.dispatchOrder(orderId, deliveryAddress);

        // 4. Guarda o registo da entrega
        return deliveryRepository.save(delivery);
    }

   @Override
    public void updateStatus(UpdateStatusCommand command) {
        Delivery delivery = deliveryRepository.findById(command.deliveryId())
                .orElseThrow(() -> new IllegalArgumentException("Entrega não encontrada com ID: " + command.deliveryId()));

        delivery.updateStatus(command.newStatus());
        deliveryRepository.save(delivery);
    }


}