package com.progtech.backend.adapter.input.rest;

import java.util.List;
import java.util.stream.Collectors;
import java.security.Principal;
import java.util.Collections;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.progtech.backend.adapter.input.rest.SellerController.ProductResponseDTO;
import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.domain.User;
import com.progtech.backend.core.port.input.CreateProductUseCase;
import com.progtech.backend.core.port.input.DeleteProductUseCase;
import com.progtech.backend.core.port.output.StoragePort;
import com.progtech.backend.core.port.output.UserRepositoryPort;
import com.progtech.backend.core.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final DeleteProductUseCase deleteProductUseCase;
    private final ProductService productService;
    private final UserRepositoryPort userRepositoryPort;
    private final StoragePort storagePort;

    public ProductController(
            CreateProductUseCase createProductUseCase,
            DeleteProductUseCase deleteProductUseCase,
            ProductService productService,
            UserRepositoryPort userRepositoryPort,
            StoragePort storagePort
    ) {
        this.createProductUseCase = createProductUseCase;
        this.deleteProductUseCase = deleteProductUseCase;
        this.productService = productService;
        this.userRepositoryPort = userRepositoryPort;
        this.storagePort = storagePort;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Product> createProduct(
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("category") String category,
            @RequestParam("priceCents") long priceCents,
            @RequestParam("currency") String currency,
            @RequestParam("stock") int stock,
            @RequestParam(value = "latitude", required = false) Double latitude,
            @RequestParam(value = "longitude", required = false) Double longitude,
            @RequestParam(value = "image", required = false) MultipartFile image,
            Principal principal
    ) {
        String email = principal.getName();
        User seller = userRepositoryPort.findUserByEmail(email)
                .orElseThrow(() -> new RuntimeException("Vendedor não encontrado para o email: " + email));

        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            imageUrl = storagePort.storeProductImage(image);
        }

        List<String> imageUrls = imageUrl != null ? List.of(imageUrl) : Collections.emptyList();

        CreateProductUseCase.CreateProductCommand enrichedCommand = new CreateProductUseCase.CreateProductCommand(
            seller.getId(),
            name,
            description,
            category,
            imageUrls,
            Collections.emptyList(),
            priceCents,
            currency,
            stock,
            latitude,
            longitude
        );

        Product product = createProductUseCase.create(enrichedCommand);
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> getAllProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long minPrice,
            @RequestParam(required = false) Long maxPrice) {

        List<Product> products = productService.searchProducts(name, category, minPrice, maxPrice);
        List<ProductResponseDTO> response = products.stream()
                .map(ProductResponseDTO::fromDomain)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    // NOVO ENDPOINT: Atualizar Produto
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @RequestBody Product updatedProduct,
            Principal principal
    ) {
        String email = principal.getName();
        User seller = userRepositoryPort.findUserByEmail(email)
                .orElseThrow(() -> new RuntimeException("Vendedor não encontrado."));

        Product existingProduct = productService.findProductById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado."));

        // Verifica se o produto pertence ao vendedor autenticado
        if (!existingProduct.getSellerId().equals(seller.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        // Atualiza apenas os campos permitidos
        Product productToSave = new Product(
                existingProduct.getId(),
                existingProduct.getSellerId(),
                updatedProduct.getName() != null ? updatedProduct.getName() : existingProduct.getName(),
                updatedProduct.getDescription() != null ? updatedProduct.getDescription() : existingProduct.getDescription(),
                updatedProduct.getCategory() != null ? updatedProduct.getCategory() : existingProduct.getCategory(),
                existingProduct.getImageUrls(),
                existingProduct.getAvailableColors(),
                updatedProduct.getPriceCents() > 0 ? updatedProduct.getPriceCents() : existingProduct.getPriceCents(),
                existingProduct.getCurrency(),
                updatedProduct.getStock() >= 0 ? updatedProduct.getStock() : existingProduct.getStock(),
                updatedProduct.getLatitude() != null ? updatedProduct.getLatitude() : existingProduct.getLatitude(),
                updatedProduct.getLongitude() != null ? updatedProduct.getLongitude() : existingProduct.getLongitude(),
                existingProduct.getCreatedAt()
        );

        Product savedProduct = productService.saveProduct(productToSave);
        return ResponseEntity.ok(savedProduct);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(
            @PathVariable Long id,
            Principal principal
    ) {
        String email = principal.getName();
        User seller = userRepositoryPort.findUserByEmail(email)
                .orElseThrow(() -> new RuntimeException("Vendedor não encontrado."));

        Product product = productService.findProductById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado."));

        String productSellerId = String.valueOf(product.getSellerId());
        String currentUserId = String.valueOf(seller.getId());

        if (!productSellerId.equals(currentUserId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Não tem permissão para eliminar este produto.");
        }

        deleteProductUseCase.deleteProduct(id);
        
        return ResponseEntity.noContent().build();
    }
}
