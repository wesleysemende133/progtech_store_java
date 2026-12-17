package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.port.output.StoragePort;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Proxy de imagens do B2 (bucket privado).
 * GET /api/images/products/{uuid}.jpg → faz GetObject no B2 e devolve os bytes.
 * Cache: 24h (as imagens são imutáveis — cada upload gera um UUID novo).
 */
@RestController
@RequestMapping("/api/images")
public class ProductImageProxyController {

    private final StoragePort storagePort;

    public ProductImageProxyController(StoragePort storagePort) {
        this.storagePort = storagePort;
    }

    @GetMapping("/products/{fileName:.+}")
    public ResponseEntity<byte[]> getProductImage(@PathVariable String fileName) {
        String objectKey = "products/" + fileName;

        try {
            // Só funciona com B2StorageAdapter (tem getObject)
            if (!(storagePort instanceof com.progtech.backend.adapter.output.storage.B2StorageAdapter b2)) {
                return ResponseEntity.notFound().build();
            }

            ResponseInputStream<GetObjectResponse> stream = b2.getObject(objectKey);
            byte[] bytes = stream.readAllBytes();
            String contentType = stream.response().contentType();

            return ResponseEntity.ok()
                    .contentType(contentType != null ? MediaType.parseMediaType(contentType) : MediaType.IMAGE_JPEG)
                    .cacheControl(CacheControl.maxAge(24, TimeUnit.HOURS).cachePublic())
                    .body(bytes);

        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler a imagem do B2", e);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
