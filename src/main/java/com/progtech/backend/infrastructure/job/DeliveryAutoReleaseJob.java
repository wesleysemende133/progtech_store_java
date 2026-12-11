package com.progtech.backend.infrastructure.job;

import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Component
public class DeliveryAutoReleaseJob {

    private static final Logger log = LoggerFactory.getLogger(DeliveryAutoReleaseJob.class);
    private final OrderRepositoryPort orderRepository;

    public DeliveryAutoReleaseJob(OrderRepositoryPort orderRepository) {
        this.orderRepository = orderRepository;
    }

    // Corre a cada hora (3600000 ms)
    @Scheduled(fixedRate = 3600000)
    @Transactional
    public void autoConfirmDeliveries() {
        log.info("A executar Job de Auto-Release de Entregas...");

        List<Order> orders = orderRepository.findAll();
        OffsetDateTime now = OffsetDateTime.now();

        for (Order order : orders) {
            if ("DELIVERED".equalsIgnoreCase(order.getStatus())) {
                // Aproximação: usa o createdAt da ordem para calcular 48h
                OffsetDateTime deliveredAt = order.getCreatedAt();
                if (deliveredAt != null && deliveredAt.plusHours(48).isBefore(now)) {
                    order.confirmReceipt();
                    orderRepository.save(order);
                    log.info("Encomenda #{} confirmada automaticamente após 48h.", order.getId());
                }
            }
        }
    }
}
