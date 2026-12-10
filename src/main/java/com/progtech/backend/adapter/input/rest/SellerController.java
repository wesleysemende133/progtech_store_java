package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.adapter.output.postgres.SpringDataOrderRepository;
import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.port.input.CreateProductUseCase;
import com.progtech.backend.core.port.input.GetSellerProductsUseCase;
import com.progtech.backend.core.port.output.OrderRepositoryPort;
import com.progtech.backend.core.port.output.ProductRepositoryPort;
import com.progtech.backend.core.port.output.UserRepositoryPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/seller")
public class SellerController {

    private final GetSellerProductsUseCase getSellerProductsUseCase;
    private final CreateProductUseCase createProductUseCase;
    private final OrderRepositoryPort orderRepositoryPort;
    private final ProductRepositoryPort productRepositoryPort;
    private final UserRepositoryPort userRepositoryPort;
    private final SpringDataOrderRepository springDataOrderRepository;

    public SellerController(GetSellerProductsUseCase getSellerProductsUseCase,
                            CreateProductUseCase createProductUseCase,
                            OrderRepositoryPort orderRepositoryPort,
                            ProductRepositoryPort productRepositoryPort,
                            UserRepositoryPort userRepositoryPort,
                            SpringDataOrderRepository springDataOrderRepository) {
        this.getSellerProductsUseCase = getSellerProductsUseCase;
        this.createProductUseCase = createProductUseCase;
        this.orderRepositoryPort = orderRepositoryPort;
        this.productRepositoryPort = productRepositoryPort;
        this.userRepositoryPort = userRepositoryPort;
        this.springDataOrderRepository = springDataOrderRepository;
    }

    @GetMapping("/products/{sellerId}")
    @PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
    public ResponseEntity<List<ProductResponseDTO>> getProductsBySeller(@PathVariable Long sellerId) {
        List<Product> products = getSellerProductsUseCase.getProductsBySeller(sellerId);
        List<ProductResponseDTO> response = products.stream()
                .map(ProductResponseDTO::fromDomain)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/products")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ProductResponseDTO> createProduct(@RequestBody CreateProductRequest request) {
        CreateProductUseCase.CreateProductCommand command = new CreateProductUseCase.CreateProductCommand(
                request.sellerId(),
                request.name(),
                request.description(),
                request.category(),
                request.imageUrls(),
                request.availableColors(),
                request.priceCents(),
                request.currency(),
                request.stock(),
                request.latitude(),
                request.longitude()
        );

        Product product = createProductUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ProductResponseDTO.fromDomain(product));
    }

    @GetMapping("/orders")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<List<SaleAlertDTO>> getSellerOrders(Authentication authentication) {
        String email = authentication.getName();
        User seller = userRepositoryPort.findUserByEmail(email)
                .orElseThrow(() -> new RuntimeException("Vendedor não encontrado"));

        List<Long> sellerProductIds = productRepositoryPort.findBySellerId(seller.getId())
                .stream()
                .map(Product::getId)
                .collect(Collectors.toList());

        List<SpringDataOrderRepository.OrderDetailsView> details = springDataOrderRepository.findAllOrderDetails();

        List<SaleAlertDTO> alerts = details.stream()
                .filter(d -> sellerProductIds.contains(d.getProductId()))
                .map(d -> new SaleAlertDTO(
                        "ORD-" + d.getOrderId(),
                        d.getProductName(),
                        d.getCustomerName() != null ? d.getCustomerName() : "Cliente #" + d.getCustomerId(),
                        d.getDeliveryAddress(),
                        d.getDeliveryLatitude(),
                        d.getDeliveryLongitude(),
                        d.getStatus(),
                        d.getCreatedAt() != null ? d.getCreatedAt().toString() : ""
                ))
                .collect(Collectors.toList());

        return ResponseEntity.ok(alerts);
    }

    @GetMapping("/metrics")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<DashboardMetricsDTO> getSellerMetrics(Authentication authentication) {
        String email = authentication.getName();
        User seller = userRepositoryPort.findUserByEmail(email)
                .orElseThrow(() -> new RuntimeException("Vendedor não encontrado"));

        List<Long> sellerProductIds = productRepositoryPort.findBySellerId(seller.getId())
                .stream()
                .map(Product::getId)
                .collect(Collectors.toList());

        List<SpringDataOrderRepository.OrderDetailsView> details = springDataOrderRepository.findAllOrderDetails();

        // Total de Vendas (número de itens vendidos)
        long totalSales = details.stream()
                .filter(d -> sellerProductIds.contains(d.getProductId()))
                .count();

        // Produtos Vendidos (quantidade)
        long productsSold = details.stream()
                .filter(d -> sellerProductIds.contains(d.getProductId()))
                .mapToLong(d -> d.getQuantity())
                .sum();

        // Receita Total (soma de todos os itens vendidos)
        long totalRevenueCents = details.stream()
                .filter(d -> sellerProductIds.contains(d.getProductId()))
                .mapToLong(d -> d.getUnitPriceCents() * d.getQuantity())
                .sum();

        // Saldo Pendente: Ordens com status PAID (pagas, mas ainda não entregues)
        long pendingBalanceCents = details.stream()
                .filter(d -> sellerProductIds.contains(d.getProductId()))
                .filter(d -> "PAID".equalsIgnoreCase(d.getStatus()))
                .mapToLong(d -> d.getUnitPriceCents() * d.getQuantity())
                .sum();

        // Saldo Disponível: Ordens com status DELIVERED (entregues, prontas para saque)
        long availableBalanceCents = details.stream()
                .filter(d -> sellerProductIds.contains(d.getProductId()))
                .filter(d -> "DELIVERED".equalsIgnoreCase(d.getStatus()))
                .mapToLong(d -> d.getUnitPriceCents() * d.getQuantity())
                .sum();

        DashboardMetricsDTO metrics = new DashboardMetricsDTO(
                (int) totalSales,
                (int) productsSold,
                totalRevenueCents,
                pendingBalanceCents,
                availableBalanceCents
        );

        return ResponseEntity.ok(metrics);
    }

    // --- DTOs ---
    public record CreateProductRequest(
            Long sellerId, String name, String description, String category,
            List<String> imageUrls, List<String> availableColors,
            long priceCents, String currency, int stock, Double latitude, Double longitude
    ) {}

    public record ProductResponseDTO(
            Long id, Long sellerId, String name, String description, String category,
            List<String> imageUrls, List<String> availableColors,
            long priceCents, String currency, int stock, Double latitude, Double longitude
    ) {
        public static ProductResponseDTO fromDomain(Product product) {
            return new ProductResponseDTO(
                    product.getId(), product.getSellerId(), product.getName(),
                    product.getDescription(), product.getCategory(), product.getImageUrls(),
                    product.getAvailableColors(), product.getPriceCents(), product.getCurrency(),
                    product.getStock(), product.getLatitude(), product.getLongitude()
            );
        }
    }

    public record SaleAlertDTO(
            String id,
            String productName,
            String buyerName,
            String deliveryLocation,
            Double deliveryLatitude,
            Double deliveryLongitude,
            String status,
            String createdAt
    ) {}

    public record DashboardMetricsDTO(
            int totalSales,
            int productsSold,
            long totalRevenueCents,
            long pendingBalanceCents,
            long availableBalanceCents
    ) {}
}
