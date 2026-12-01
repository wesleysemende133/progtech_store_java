package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.input.GetSellerProductsUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/seller")
public class SellerController {

    private final GetSellerProductsUseCase getSellerProductsUseCase;

    public SellerController(GetSellerProductsUseCase getSellerProductsUseCase) {
        this.getSellerProductsUseCase = getSellerProductsUseCase;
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

    public record ProductResponseDTO(
            Long id,
            Long sellerId,
            String name,
            String description,
            String category,
            String imageUrl,
            long priceCents,
            String currency,
            int stock
    ) {
        public static ProductResponseDTO fromDomain(Product product) {
            return new ProductResponseDTO(
                    product.getId(),
                    product.getSellerId(),
                    product.getName(),
                    product.getDescription(),
                    product.getCategory(),
                    product.getImageUrl(),
                    product.getPriceCents(),
                    product.getCurrency(),
                    product.getStock()
            );
        }
    }
}