package com.progtech.backend.core.port.output;

import com.progtech.backend.core.domain.Delivery;
import java.util.List;
import java.util.Optional;

public interface DeliveryRepositoryPort {
    Delivery save(Delivery delivery);
    Optional<Delivery> findById(Long id);
    Optional<Delivery> findByOrderId(Long orderId);
    List<Delivery> findAll();
    List<Delivery> findByStatus(Delivery.Status status);

    // NOVOS (Open/Closed — estende, não substitui)
    List<Delivery> findByCourierId(Long courierId);
    List<Delivery> findByCourierIdAndStatus(Long courierId, Delivery.Status status);
}
