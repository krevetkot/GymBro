package ru.itmo.gymbro.file.adapter.out.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetObjectResponse;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class MinioStorageTest {
    private final MinioClient client = Mockito.mock(MinioClient.class);

    @Test
    void createsMissingBucketAndStoresRetrievesAndRemovesObject() throws Exception {
        when(client.bucketExists(any(BucketExistsArgs.class))).thenReturn(false);
        MinioStorage storage = new MinioStorage(client, "gymbro-files");
        UUID id = UUID.randomUUID();
        GetObjectResponse response = Mockito.mock(GetObjectResponse.class);
        when(client.getObject(any(GetObjectArgs.class))).thenReturn(response);

        storage.put(id, new ByteArrayInputStream(new byte[] {1}), 1, "image/png");
        assertThat(storage.get(id)).isSameAs(response);
        storage.delete(id);

        verify(client).makeBucket(any(MakeBucketArgs.class));
        verify(client).putObject(any(PutObjectArgs.class));
        verify(client).removeObject(any(RemoveObjectArgs.class));
    }

    @Test
    void surfacesStorageFailuresAsServiceUnavailableErrors() throws Exception {
        when(client.bucketExists(any(BucketExistsArgs.class))).thenReturn(true);
        MinioStorage storage = new MinioStorage(client, "gymbro-files");
        UUID id = UUID.randomUUID();
        when(client.getObject(any(GetObjectArgs.class))).thenThrow(new IOException("down"));

        assertThatThrownBy(() -> storage.get(id))
                .isInstanceOf(StorageUnavailableException.class).hasCauseInstanceOf(IOException.class);
    }

    @Test
    void rejectsUnavailableBucketAtStartup() throws Exception {
        when(client.bucketExists(any(BucketExistsArgs.class))).thenThrow(new IOException("down"));
        assertThatThrownBy(() -> new MinioStorage(client, "gymbro-files"))
                .isInstanceOf(StorageUnavailableException.class);
    }
}
