package com.progtech.backend.infrastructure.job;

import com.progtech.backend.core.domain.Delivery;
import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.port.output.DeliveryRepositoryPort;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
public class DeliveryAutoReleaseJob {

    private static final Logger log = LoggerFactory.getLogger(DeliveryAutoReleaseJob.class);
    private static final long AUTO_RELEASE_HOURS = 48;

    private final DeliveryRepositoryPort deliveryRepository;
    private final OrderRepositoryPort orderRepository;

    public DeliveryAutoReleaseJob(DeliveryRepositoryPort deliveryRepository,
                                  OrderRepositoryPort orderRepository) {
        this.deliveryRepository = deliveryRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Corre a cada hora.
     * 1. Procura Deliveries em DISPATCHED há mais de 48h.
     * 2. Marca-as como DELIVERED.
     * 3. Marca a Order correspondente como DELIVERED.
     */
    @Scheduled(fixedRate = 3600000) // 1 hora
    @Transactional
    public void autoReleaseStaleDeliveries() {
        log.info("Job de Auto-Release: a procurar entregas em DISPATCHED há mais de {}h...", AUTO_RELEASE_HOURS);

        List<Delivery> dispatched = deliveryRepository.findByStatus(Delivery.Status.DISPATCHED);
        Instant threshold = Instant.now().minus(AUTO_RELEASE_HOURS, ChronoUnit.HOURS);

        int count = 0;
        for (Delivery delivery : dispatched) {
            // Se a entrega foi criada há mais de 48h e ainda está DISPATCHED
            if (delivery.getCreatedAt() != null && delivery.getCreatedAt().isBefore(threshold)) {
                delivery.autoDeliver(); // DISPATCHED → DELIVERED
                deliveryRepository.save(delivery);

                Order order = orderRepository.findById(delivery.getOrderId()).orElse(null);
                if (order != null && !"DELIVERED".equalsIgnoreCase(order.getStatus())) {
                    order.markAsDelivered();
                    orderRepository.save(order);
                    log.info("Entrega #{} (Order #{}) auto-entregue após {}h.",
                            delivery.getId(), order.getId(), AUTO_RELEASE_HOURS);
                }
                count++;
            }
        }

        if (count == 0) {
            log.info("Job de Auto-Release: nenhuma entrega elegível.");
        } else {
            log.info("Job de Auto-Release: {} entrega(s) auto-entregue(s).", count);
        }
    }
}
