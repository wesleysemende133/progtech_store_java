package com.progtech.backend.adapter.output.storage;

import com.progtech.backend.core.port.output.StoragePort;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Component
public class LocalStorageAdapter implements StoragePort {

    // Diretório externo persistente fora do projeto (ex: /var/app/loja/uploads ou pasta dedicada no servidor)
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
            // Gera um nome único e seguro para evitar conflitos e injeções
            String fileName = UUID.randomUUID().toString() + ".jpg"; // ou .webp se suportado pelo encoder
            Path destinationPath = Paths.get(uploadDir + fileName);

            // Redimensiona (máximo 1200px de largura) e comprime a qualidade para 80% (remove pesos mortos de 30MB)
            Thumbnails.of(file.getInputStream())
                    .size(1200, 1200)
                    .outputQuality(0.80)
                    .outputFormat("jpg")
                    .toFile(destinationPath.toFile());

            // Retorna a URL relativa ou o caminho acessível pelo ResourceHandler do Spring
            return "/uploads/products/" + fileName;

        } catch (IOException e) {
            throw new RuntimeException("Erro ao processar e guardar a imagem", e);
        }
    }
}
