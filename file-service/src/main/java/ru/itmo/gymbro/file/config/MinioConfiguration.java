package ru.itmo.gymbro.file.config;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class MinioConfiguration {
    @Bean
    MinioClient minioClient(@Value("${gymbro.files.endpoint}") String endpoint,
                            @Value("${gymbro.files.access-key}") String accessKey,
                            @Value("${gymbro.files.secret-key}") String secretKey) {
        return MinioClient.builder().endpoint(endpoint).credentials(accessKey, secretKey).build();
    }
}
