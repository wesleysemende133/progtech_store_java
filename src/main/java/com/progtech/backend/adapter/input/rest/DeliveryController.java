package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.adapter.input.rest.SellerController.ProductResponseDTO;
import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.input.CreateProductUseCase;
import com.progtech.backend.core.port.input.UpdateDeliveryStatusUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/deliveries")
public class DeliveryController {

    private final UpdateDeliveryStatusUseCase updateDeliveryStatusUseCase;
    private final CreateProductUseCase createProductUseCase;

    public DeliveryController(UpdateDeliveryStatusUseCase updateDeliveryStatusUseCase, CreateProductUseCase createProductUseCase) {
        this.updateDeliveryStatusUseCase = updateDeliveryStatusUseCase;
        this.createProductUseCase = createProductUseCase;
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('SELLER') or hasRole('ADMIN')")
    public ResponseEntity<Void> updateStatus(
            @PathVariable Long id,
            @RequestBody StatusUpdateRequest request) {
        
        var command = new UpdateDeliveryStatusUseCase.UpdateStatusCommand(id, request.status());
        updateDeliveryStatusUseCase.updateStatus(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/products")
    @PreAuthorize("hasRole('SELLER')")
    public ResponseEntity<ProductResponseDTO> createProduct(
            @RequestBody CreateProductRequest request,
            @AuthenticationPrincipal org.springframework.security.core.userdetails.UserDetails userDetails
    ) {
        // Exemplo de comando mapeado para o caso de uso de criação de produtos
        CreateProductUseCase.CreateProductCommand command = new CreateProductUseCase.CreateProductCommand(
                request.sellerId(),
                request.name(),
                request.description(),
                request.category(),
                request.imageUrl(),
                request.priceCents(),
                request.currency(),
                request.stock()
        );
        
        Product product = createProductUseCase.create(command);
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED)
                .body(ProductResponseDTO.fromDomain(product));
    }

    public record CreateProductRequest(
            Long sellerId,
            String name,
            String description,
            String category,
            String imageUrl,
            long priceCents,
            String currency,
            int stock
    ) {}

    public record StatusUpdateRequest(String status) {}
}