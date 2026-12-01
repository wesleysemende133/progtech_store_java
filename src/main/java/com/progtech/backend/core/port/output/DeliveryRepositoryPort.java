package com.progtech.backend.core.port.output;

import com.progtech.backend.core.domain.Delivery;
import java.util.Optional;

public interface DeliveryRepositoryPort {
    Delivery save(Delivery delivery);
    Optional<Delivery> findById(Long id);
    Optional<Delivery> findByOrderId(Long orderId);
}