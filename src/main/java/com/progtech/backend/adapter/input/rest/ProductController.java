package com.progtech.backend.adapter.input.rest;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.input.CreateProductUseCase;
import com.progtech.backend.core.service.ProductService;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final ProductService productService;

    public ProductController(CreateProductUseCase createProductUseCase, ProductService productService) {
        this.createProductUseCase = createProductUseCase;
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody CreateProductUseCase.CreateProductCommand command) {
        Product product = createProductUseCase.create(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        List<Product> products = productService.findAllProducts();
        return ResponseEntity.ok(products);
    }
}