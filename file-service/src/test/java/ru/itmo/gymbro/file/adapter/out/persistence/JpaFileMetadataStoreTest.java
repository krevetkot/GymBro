package ru.itmo.gymbro.file.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import ru.itmo.gymbro.file.domain.FilePurpose;
import ru.itmo.gymbro.file.domain.StoredFile;

class JpaFileMetadataStoreTest {
    private final FileJpaRepository repository = Mockito.mock(FileJpaRepository.class);
    private final JpaFileMetadataStore store = new JpaFileMetadataStore(repository);
    private final StoredFile file = new StoredFile(UUID.randomUUID(), 7, FilePurpose.CERTIFICATE,
            "certificate.pdf", "application/pdf", 42, Instant.parse("2026-01-01T00:00:00Z"));

    @Test
    void mapsFileToEntityAndBack() {
        when(repository.save(any(FileEntity.class))).thenAnswer(call -> call.getArgument(0));
        assertThat(store.save(file)).isEqualTo(file);
    }

    @Test
    void findsAndMapsMetadata() {
        when(repository.findById(file.id())).thenReturn(Optional.of(new FileEntity(file)));
        assertThat(store.findById(file.id())).contains(file);
        assertThat(store.findById(UUID.randomUUID())).isEmpty();
    }

    @Test
    void deletesMetadataById() {
        store.delete(file.id());
        verify(repository).deleteById(file.id());
    }
}
