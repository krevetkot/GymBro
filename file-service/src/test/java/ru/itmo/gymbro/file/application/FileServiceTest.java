package ru.itmo.gymbro.file.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.Instant;
import java.util.Optional;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import ru.itmo.gymbro.events.EventPublisher;
import ru.itmo.gymbro.events.FileDeleted;
import ru.itmo.gymbro.events.FileUploaded;
import ru.itmo.gymbro.file.application.port.out.FileMetadataStore;
import ru.itmo.gymbro.file.application.port.out.ObjectStorage;
import ru.itmo.gymbro.file.domain.FilePurpose;
import ru.itmo.gymbro.file.domain.StoredFile;

class FileServiceTest {
    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a, 1};
    private final FileMetadataStore metadata = Mockito.mock(FileMetadataStore.class);
    private final ObjectStorage storage = Mockito.mock(ObjectStorage.class);
    private final EventPublisher events = Mockito.mock(EventPublisher.class);
    private final FileService service = new FileService(metadata, storage, events, 10);
    private final StoredFile file = new StoredFile(UUID.randomUUID(), 2, FilePurpose.PROFILE,
            "photo.png", "image/png", PNG.length, Instant.parse("2026-01-01T10:00:00Z"));

    @Test
    void uploadChecksSignatureSanitizesNameAndPublishesEvent() throws Exception {
        when(metadata.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        doAnswer(invocation -> {
            InputStream input = invocation.getArgument(1);
            assertThat(input.readAllBytes()).containsExactly(PNG);
            return null;
        }).when(storage).put(any(), any(), anyLong(), anyString());

        StoredFile saved = service.upload(2, FilePurpose.PROFILE, "folder\\photo.png",
                "image/png", PNG.length, new ByteArrayInputStream(PNG));

        assertThat(saved.originalName()).isEqualTo("photo.png");
        assertThat(saved.ownerId()).isEqualTo(2);
        verify(events).publish(any(FileUploaded.class));
    }

    @Test
    void rejectsUnsupportedOrSpoofedContentBeforeStorage() {
        assertThatThrownBy(() -> service.upload(2, FilePurpose.PROFILE, "fake.png", "image/png",
                4, new ByteArrayInputStream(new byte[] {1, 2, 3, 4})))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.upload(2, FilePurpose.PROFILE, "file.pdf", "application/pdf",
                4, new ByteArrayInputStream(new byte[] {1, 2, 3, 4})))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.upload(2, FilePurpose.OTHER, "file.exe", "application/x-msdownload",
                4, new ByteArrayInputStream(new byte[] {1, 2, 3, 4})))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.upload(2, FilePurpose.PROFILE, "large.png", "image/png",
                11, new ByteArrayInputStream(PNG)))
                .isInstanceOf(IllegalArgumentException.class);
        verify(storage, never()).put(any(), any(), anyLong(), anyString());
    }

    @Test
    void failedMetadataInsertRemovesUploadedObject() {
        when(metadata.save(any())).thenThrow(new IllegalStateException("database failed"));

        assertThatThrownBy(() -> service.upload(2, FilePurpose.PROFILE, "photo.png", "image/png",
                PNG.length, new ByteArrayInputStream(PNG))).isInstanceOf(IllegalStateException.class);

        ArgumentCaptor<UUID> key = ArgumentCaptor.forClass(UUID.class);
        verify(storage).put(key.capture(), any(), anyLong(), anyString());
        verify(storage).delete(key.getValue());
        verify(events, never()).publish(any());
    }

    @Test
    void fileAccessIsScopedToOwnerOrAdmin() {
        when(metadata.findById(file.id())).thenReturn(Optional.of(file));
        when(storage.get(file.id())).thenReturn(new ByteArrayInputStream(PNG));

        assertThat(service.metadata(file.id(), 2, false)).isEqualTo(file);
        assertThat(service.download(file.id(), 3, true).metadata()).isEqualTo(file);
        assertThatThrownBy(() -> service.metadata(file.id(), 3, false))
                .isInstanceOf(FileAccessDeniedException.class);
        assertThatThrownBy(() -> service.metadata(UUID.randomUUID(), 2, false))
                .isInstanceOf(FileNotFoundException.class);
    }

    @Test
    void deletionRemovesObjectAndPublishesTombstone() {
        when(metadata.findById(file.id())).thenReturn(Optional.of(file));

        service.delete(file.id(), 2, false);

        verify(metadata).delete(file.id());
        verify(storage).delete(file.id());
        verify(events).publish(any(FileDeleted.class));
    }

    @Test
    void deletedUserLosesAllOwnedFiles() {
        when(metadata.findByOwnerId(2)).thenReturn(List.of(file));

        service.deleteOwnedBy(2);

        verify(storage).delete(file.id());
        verify(metadata).delete(file.id());
        verify(events).publish(any(FileDeleted.class));
    }
}
