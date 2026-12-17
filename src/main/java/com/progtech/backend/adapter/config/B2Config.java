package com.progtech.backend.adapter.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;

import java.net.URI;

/**
 * Configura o S3Client para o Backblaze B2 (S3-Compatible API).
 * Região: us-east-005
 * Só é ativado quando storage.provider=b2 (em produção).
 */
@Configuration
@ConditionalOnProperty(name = "storage.provider", havingValue = "b2")
public class B2Config {

    @Bean
    public S3Client s3Client(
            @Value("${backblaze.b2.endpoint}") String endpoint,
            @Value("${backblaze.b2.region}") String region,
            @Value("${backblaze.b2.key-id}") String keyId,
            @Value("${backblaze.b2.application-key}") String applicationKey
    ) {
        S3Configuration serviceConfig = S3Configuration.builder()
                .pathStyleAccessEnabled(true)      // B2 requer path-style
                .chunkedEncodingEnabled(false)     // ⚠️ crítico para compatibilidade S3
                .build();

        return S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(keyId, applicationKey)))
                .region(Region.of(region))
                .serviceConfiguration(serviceConfig)
                .build();
    }
}
