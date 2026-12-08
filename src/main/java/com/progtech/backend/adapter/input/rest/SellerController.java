package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.input.CreateProductUseCase;
import com.progtech.backend.core.port.input.GetSellerProductsUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/seller")
public class SellerController {

    private final GetSellerProductsUseCase getSellerProductsUseCase;
    private final CreateProductUseCase createProductUseCase;

    public SellerController(GetSellerProductsUseCase getSellerProductsUseCase,
                            CreateProductUseCase createProductUseCase) {
        this.getSellerProductsUseCase = getSellerProductsUseCase;
        this.createProductUseCase = createProductUseCase;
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

    public record CreateProductRequest(
            Long sellerId,
            String name,
            String description,
            String category,
            List<String> imageUrls,
            List<String> availableColors,
            long priceCents,
            String currency,
            int stock,
            Double latitude,
            Double longitude
    ) {}

    public record ProductResponseDTO(
            Long id,
            Long sellerId,
            String name,
            String description,
            String category,
            List<String> imageUrls,
            List<String> availableColors,
            long priceCents,
            String currency,
            int stock,
            Double latitude,
            Double longitude
    ) {
        public static ProductResponseDTO fromDomain(Product product) {
            return new ProductResponseDTO(
                    product.getId(),
                    product.getSellerId(),
                    product.getName(),
                    product.getDescription(),
                    product.getCategory(),
                    product.getImageUrls(),
                    product.getAvailableColors(),
                    product.getPriceCents(),
                    product.getCurrency(),
                    product.getStock(),
                    product.getLatitude(),
                    product.getLongitude()
            );
        }
    }
}
