package com.progtech.backend.adapter.output.storage;

import com.progtech.backend.core.port.output.StoragePort;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.UUID;

/**
 * Armazenamento de imagens de produtos no Backblaze B2 (bucket privado).
 * - Redimensiona (1200px) + comprime (80%) com Thumbnailator.
 * - Faz upload para o bucket B2.
 * - Devolve a URL do PROXY do backend (não a URL do B2 — o bucket é privado).
 * - O proxy (ProductImageProxyController) faz GetObject e devolve os bytes.
 *
 * Só é ativado quando storage.provider=b2 (em produção).
 */
@Component
@ConditionalOnProperty(name = "storage.provider", havingValue = "b2")
public class B2StorageAdapter implements StoragePort {

    private final S3Client s3Client;
    private final String bucket;
    private final String backendBaseUrl;

    public B2StorageAdapter(S3Client s3Client,
                            @Value("${backblaze.b2.bucket}") String bucket,
                            @Value("${app.backend.base-url:http://localhost:8080}") String backendBaseUrl) {
        this.s3Client = s3Client;
        this.bucket = bucket;
        this.backendBaseUrl = backendBaseUrl;
    }

    @Override
    public String storeProductImage(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("O ficheiro de imagem está vazio.");
        }

        try {
            // 1) Redimensionar + comprimir em memória
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Thumbnails.of(file.getInputStream())
                    .size(1200, 1200)
                    .outputQuality(0.80)
                    .outputFormat("jpg")
                    .toOutputStream(out);

            byte[] bytes = out.toByteArray();

            // 2) Object key único
            String objectKey = "products/" + UUID.randomUUID() + ".jpg";

            // 3) Upload para B2
            PutObjectRequest request = PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectKey)
                    .contentType("image/jpeg")
                    .build();

            s3Client.putObject(request, RequestBody.fromInputStream(
                    new ByteArrayInputStream(bytes), bytes.length));

            // 4) URL do PROXY do backend (não a URL do B2 — bucket privado)
            return backendBaseUrl + "/api/images/" + objectKey;

        } catch (IOException e) {
            throw new RuntimeException("Erro ao processar e guardar a imagem no B2", e);
        }
    }

    /**
     * Lê os bytes de um objecto do B2 (usado pelo proxy).
     */
    public ResponseInputStream<GetObjectResponse> getObject(String objectKey) {
        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(bucket)
                .key(objectKey)
                .build();
        return s3Client.getObject(request);
    }
}
