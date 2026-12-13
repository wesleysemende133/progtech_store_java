package com.progtech.backend.adapter.output.postgres;

import com.progtech.backend.adapter.output.postgres.entity.DeliveryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataDeliveryRepository extends JpaRepository<DeliveryJpaEntity, Long> {
    Optional<DeliveryJpaEntity> findByOrderId(Long orderId);
    List<DeliveryJpaEntity> findByStatus(String status);

    // NOVOS
    List<DeliveryJpaEntity> findByCourierId(Long courierId);
    List<DeliveryJpaEntity> findByCourierIdAndStatus(Long courierId, String status);
}
