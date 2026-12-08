package com.progtech.backend.core.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.progtech.backend.core.domain.Product;
import com.progtech.backend.core.port.input.CreateProductUseCase;
import com.progtech.backend.core.port.input.DeleteProductUseCase;
import com.progtech.backend.core.port.output.ProductRepositoryPort;

public class ProductService implements CreateProductUseCase, DeleteProductUseCase {

    private final ProductRepositoryPort productRepository;

    public ProductService(ProductRepositoryPort productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Product create(CreateProductCommand command) {
        // 1. Instancia a entidade de domínio com listas de imagens, cores e coordenadas
        Product product = new Product(
            null, // ID gerado pela base de dados
            command.sellerId(),
            command.name(),
            command.description(),
            command.category(),
            command.imageUrls(),
            command.availableColors(),
            command.priceCents(),
            command.currency(),
            command.stock(),
            command.latitude(),
            command.longitude(),
            Instant.now()
        );

        // 2. Persiste utilizando a porta de saída
        return productRepository.save(product);
    }

    public List<Product> findAllProducts() {
        return productRepository.findAll();
    }

    public Optional<Product> findProductById(Long id) {
        return productRepository.findById(id);
    }

    public List<Product> searchProducts(String name, String category, Long minPriceCents, Long maxPriceCents) {
        return productRepository.findFiltered(name, category, minPriceCents, maxPriceCents);
    }

    @Override
    public void deleteProduct(Long id) {
        // 1. Procura o produto para garantir que existe e obter os caminhos das imagens
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado com o ID: " + id));

        // 2. Remove os ficheiros físicos de todas as imagens guardadas localmente
        if (product.getImageUrls() != null) {
            for (String imageUrl : product.getImageUrls()) {
                if (imageUrl != null && imageUrl.startsWith("/uploads/")) {
                    try {
                        String fileName = imageUrl.substring(imageUrl.lastIndexOf("/") + 1);
                        String uploadDir = System.getProperty("user.home") + "/progtech-uploads/products/";
                        Path filePath = Paths.get(uploadDir, fileName);
                        Files.deleteIfExists(filePath);
                    } catch (Exception e) {
                        System.err.println("Aviso: Não foi possível apagar o ficheiro físico da imagem: " + e.getMessage());
                    }
                }
            }
        }

        // 3. Remove o produto da base de dados através da porta de saída
        productRepository.deleteById(id);
    }
}
