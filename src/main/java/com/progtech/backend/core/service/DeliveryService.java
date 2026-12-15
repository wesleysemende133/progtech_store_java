package com.progtech.backend.core.service;

import com.progtech.backend.core.domain.Delivery;
import com.progtech.backend.core.domain.LedgerAccount;
import com.progtech.backend.core.domain.LedgerEntry;
import com.progtech.backend.core.domain.LedgerTransaction;
import com.progtech.backend.core.domain.Order;
import com.progtech.backend.core.domain.OrderItem;
import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.input.LedgerUseCase;
import com.progtech.backend.core.port.input.UpdateDeliveryStatusUseCase;
import com.progtech.backend.core.port.output.DeliveryRepositoryPort;
import com.progtech.backend.core.port.output.DeliveryStrategy;
import com.progtech.backend.core.port.output.DistanceCalculator;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.port.output.ProductRepositoryPort;
import com.progtech.backend.core.service.strategy.GeoDistanceDeliveryStrategy;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DeliveryService implements UpdateDeliveryStatusUseCase {

    private final DeliveryRepositoryPort deliveryRepository;
    private final OrderRepositoryPort orderRepository;
    private final DeliveryContextService deliveryContextService;
    private final DistanceCalculator distanceCalculator;
    private final LedgerUseCase ledgerUseCase;
    private final ProductRepositoryPort productRepository;

    public DeliveryService(DeliveryRepositoryPort deliveryRepository,
                           OrderRepositoryPort orderRepository,
                           DeliveryContextService deliveryContextService,
                           DistanceCalculator distanceCalculator,
                           LedgerUseCase ledgerUseCase,
                           ProductRepositoryPort productRepository) {
        this.deliveryRepository = deliveryRepository;
        this.orderRepository = orderRepository;
        this.deliveryContextService = deliveryContextService;
        this.distanceCalculator = distanceCalculator;
        this.ledgerUseCase = ledgerUseCase;
        this.productRepository = productRepository;
    }

    @Transactional
    public Delivery createDeliveryWithGeo(Long orderId, String deliveryAddress,
                                          Double pickupLat, Double pickupLon,
                                          Double deliveryLat, Double deliveryLon,
                                          String providerType) {
        DeliveryStrategy strategy = deliveryContextService.getStrategy(providerType);

        long shippingFeeCents;
        if (strategy instanceof GeoDistanceDeliveryStrategy geoStrategy &&
                hasCoordinates(pickupLat, pickupLon, deliveryLat, deliveryLon)) {
            double distanceKm = distanceCalculator.calculateDistance(pickupLat, pickupLon, deliveryLat, deliveryLon);
            shippingFeeCents = geoStrategy.calculateFeeWithDistance(distanceKm);
        } else {
            shippingFeeCents = strategy.calculateFee(deliveryAddress);
        }

        Delivery delivery = new Delivery(
                null, orderId, deliveryAddress,
                pickupLat, pickupLon,
                deliveryLat, deliveryLon,
                shippingFeeCents,
                Delivery.Status.AWAITING_COURIER,
                Instant.now()
        );

        strategy.dispatchOrder(orderId, deliveryAddress);
        return deliveryRepository.save(delivery);
    }

    private boolean hasCoordinates(Double pickupLat, Double pickupLon,
                                   Double deliveryLat, Double deliveryLon) {
        return pickupLat != null && pickupLon != null
                && deliveryLat != null && deliveryLon != null;
    }

    public List<Delivery> findNearbyDeliveries(double lat, double lng, double radiusKm) {
        return deliveryRepository.findByStatus(Delivery.Status.AWAITING_COURIER).stream()
                .filter(d -> d.getDeliveryLatitude() != null && d.getDeliveryLongitude() != null)
                .filter(d -> distanceCalculator.calculateDistance(lat, lng, d.getDeliveryLatitude(), d.getDeliveryLongitude()) <= radiusKm)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateStatus(UpdateStatusCommand command) {
        Delivery delivery = deliveryRepository.findById(command.deliveryId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Entrega não encontrada com ID: " + command.deliveryId()));

        Delivery.Status newStatus = Delivery.Status.valueOf(command.newStatus());

        // DISPATCHED → usa assignCourier(Long) quando courierId vier preenchido
        if (newStatus == Delivery.Status.DISPATCHED) {
            if (command.courierId() != null) {
                delivery.assignCourier(command.courierId());
            } else {
                delivery.assignCourier(); // compatibilidade
            }
        } else {
            delivery.updateStatus(newStatus);
        }

        deliveryRepository.save(delivery);

        if (newStatus == Delivery.Status.DELIVERED) {
            // 1) Order → DELIVERED (ganhos ficam pendentes até confirmação do cliente)
            Order order = orderRepository.findById(delivery.getOrderId())
                    .orElseThrow(() -> new RuntimeException(
                            "Encomenda não encontrada com ID: " + delivery.getOrderId()));
            order.markAsDelivered();
            orderRepository.save(order);
        }
    }

    /**
     * Liberta os ganhos pendentes no ledger apenas após confirmação de receção pelo cliente.
     */
    @Transactional
    public void settleEarningsOnCustomerConfirmation(Long deliveryId) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Entrega não encontrada com ID: " + deliveryId));

        if (delivery.getStatus() != Delivery.Status.DELIVERED) {
            throw new IllegalStateException(
                    "Só é possível liquidar ganhos de entregas já marcadas como DELIVERED.");
        }

        Order order = orderRepository.findById(delivery.getOrderId())
                .orElseThrow(() -> new RuntimeException(
                        "Encomenda não encontrada com ID: " + delivery.getOrderId()));

        creditCourierIfApplicable(delivery);
        creditSellers(order);
    }

    /**
     * Regista no ledger a taxa de entrega do estafeta (dupla entrada):
     *   Débito  platform:cash                    +shippingFeeCents
     *   Crédito courier:payable:{courierId}      -shippingFeeCents
     */
    private void creditCourierIfApplicable(Delivery delivery) {
        Long courierId = delivery.getCourierId();
        long earnings = delivery.getCourierEarningsCents();

        if (courierId == null || earnings <= 0) {
            return;
        }

        String courierAccount = LedgerAccount.courierPayable(courierId);

        LedgerEntry debitCash = new LedgerEntry(
                null,
                LedgerAccount.PLATFORM_CASH,
                earnings,
                "Taxa de entrega #" + delivery.getId(),
                delivery.getOrderId(),
                null
        );
        LedgerEntry creditCourier = new LedgerEntry(
                null,
                courierAccount,
                -earnings,
                "Taxa de entrega #" + delivery.getId(),
                delivery.getOrderId(),
                null
        );

        ledgerUseCase.recordTransaction(new LedgerTransaction(
                "Taxa de entrega #" + delivery.getId(),
                delivery.getOrderId(),
                List.of(debitCash, creditCourier)
        ));
    }

    /**
     * Regista no ledger a venda de cada seller da encomenda (dupla entrada):
     *   Débito  platform:cash                       +totalCents
     *   Crédito seller:payable:{sellerId}           -totalCents
     *
     * O preço do produto é o que o cliente pagou. O seller recebe o valor total
     * do(s) seu(s) item(s) (o modelo pode ser ajustado — ex.: retirar comissão).
     */
    private void creditSellers(Order order) {
        if (order.getItems() == null || order.getItems().isEmpty()) {
            return;
        }

        // Agrupar por seller
        Map<Long, Long> sellerTotals = new HashMap<>();
        for (OrderItem item : order.getItems()) {
            if (item.getProductId() == null) continue;
            Product product = productRepository.findById(item.getProductId()).orElse(null);
            if (product == null || product.getSellerId() == null) continue;

            long itemTotal = item.getTotalPriceCents();
            if (itemTotal <= 0) continue;

            sellerTotals.merge(product.getSellerId(), itemTotal, Long::sum);
        }

        // Creditar cada seller
        for (Map.Entry<Long, Long> entry : sellerTotals.entrySet()) {
            Long sellerId = entry.getKey();
            long totalCents = entry.getValue();
            if (totalCents <= 0) continue;

            String sellerAccount = LedgerAccount.sellerPayable(sellerId);

            LedgerEntry debitCash = new LedgerEntry(
                    null,
                    LedgerAccount.PLATFORM_CASH,
                    totalCents,
                    "Venda #" + order.getId() + " — seller " + sellerId,
                    order.getId(),
                    null
            );
            LedgerEntry creditSeller = new LedgerEntry(
                    null,
                    sellerAccount,
                    -totalCents,
                    "Venda #" + order.getId() + " — seller " + sellerId,
                    order.getId(),
                    null
            );

            ledgerUseCase.recordTransaction(new LedgerTransaction(
                    "Venda #" + order.getId() + " (seller " + sellerId + ")",
                    order.getId(),
                    List.of(debitCash, creditSeller)
            ));
        }
    }
}
