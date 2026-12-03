package ru.itmo.gymbro.file.adapter.out.storage;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import java.io.InputStream;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import ru.itmo.gymbro.file.application.port.out.ObjectStorage;

@Component
public class MinioStorage implements ObjectStorage {
    private final MinioClient client;
    private final String bucket;

    public MinioStorage(MinioClient client, @Value("${gymbro.files.bucket}") String bucket) {
        this.client = client;
        this.bucket = bucket;
        try {
            if (!client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
                client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
        } catch (Exception error) {
            throw new StorageUnavailableException("Не удалось подготовить файловое хранилище", error);
        }
    }

    @Override
    public void put(UUID id, InputStream content, long size, String contentType) {
        try {
            client.putObject(PutObjectArgs.builder().bucket(bucket).object(id.toString())
                    .stream(content, size, -1).contentType(contentType).build());
        } catch (Exception error) {
            throw new StorageUnavailableException("Не удалось загрузить файл", error);
        }
    }

    @Override
    public InputStream get(UUID id) {
        try {
            return client.getObject(GetObjectArgs.builder().bucket(bucket).object(id.toString()).build());
        } catch (Exception error) {
            throw new StorageUnavailableException("Не удалось прочитать файл", error);
        }
    }

    @Override
    public void delete(UUID id) {
        try {
            client.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(id.toString()).build());
        } catch (Exception error) {
            throw new StorageUnavailableException("Не удалось удалить файл", error);
        }
    }
}
