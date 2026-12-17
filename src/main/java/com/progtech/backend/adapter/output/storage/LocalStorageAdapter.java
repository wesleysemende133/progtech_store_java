package com.progtech.backend.adapter.output.storage;

import com.progtech.backend.core.port.output.StoragePort;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Armazenamento local (disco) — usado em desenvolvimento.
 * Só é ativado quando storage.provider=local (ou não definido).
 */
@Component
@ConditionalOnProperty(name = "storage.provider", havingValue = "local", matchIfMissing = true)
public class LocalStorageAdapter implements StoragePort {

    private final String uploadDir = System.getProperty("user.home") + "/progtech-uploads/products/";

    public LocalStorageAdapter() {
        try {
            Path path = Paths.get(uploadDir);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }
        } catch (IOException e) {
            throw new RuntimeException("Não foi possível criar o diretório de uploads", e);
        }
    }

    @Override
    public String storeProductImage(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("O ficheiro de imagem está vazio.");
        }

        try {
            String fileName = UUID.randomUUID().toString() + ".jpg";
            Path destinationPath = Paths.get(uploadDir + fileName);

            Thumbnails.of(file.getInputStream())
                    .size(1200, 1200)
                    .outputQuality(0.80)
                    .outputFormat("jpg")
                    .toFile(destinationPath.toFile());

            return "/uploads/products/" + fileName;

        } catch (IOException e) {
            throw new RuntimeException("Erro ao processar e guardar a imagem", e);
        }
    }
}
