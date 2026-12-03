package ru.itmo.gymbro.file.adapter.out.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.minio.MinioClient;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.containers.wait.strategy.Wait;

@Testcontainers
class MinioStorageIntegrationTest {
    private static final String USER = "gymbro";
    private static final String PASSWORD = "gymbro-dev-password";

    @Container
    static final GenericContainer<?> MINIO = new GenericContainer<>(
            DockerImageName.parse("soldevelo/minio:2025.10.15"))
            .withExposedPorts(9000)
            .withEnv("MINIO_ROOT_USER", USER)
            .withEnv("MINIO_ROOT_PASSWORD", PASSWORD)
            .waitingFor(Wait.forHttp("/minio/health/live").forPort(9000));

    @Test
    void storesDownloadsAndDeletesFileInRealMinio() throws Exception {
        MinioClient client = MinioClient.builder()
                .endpoint("http://" + MINIO.getHost() + ":" + MINIO.getMappedPort(9000))
                .credentials(USER, PASSWORD)
                .build();
        MinioStorage storage = new MinioStorage(client, "gymbro-test-files");
        byte[] content = "%PDF-1.7\nGymBro test".getBytes(StandardCharsets.UTF_8);
        UUID id = UUID.randomUUID();

        storage.put(id, new ByteArrayInputStream(content), content.length, "application/pdf");
        try (var download = storage.get(id)) {
            assertThat(download.readAllBytes()).isEqualTo(content);
        }

        storage.delete(id);
        assertThatThrownBy(() -> storage.get(id)).isInstanceOf(StorageUnavailableException.class);
    }
}
