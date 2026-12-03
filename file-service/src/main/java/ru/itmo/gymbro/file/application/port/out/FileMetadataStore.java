package ru.itmo.gymbro.file.application.port.out;

import java.util.Optional;
import java.util.List;
import java.util.UUID;
import ru.itmo.gymbro.file.domain.StoredFile;

public interface FileMetadataStore {
    StoredFile save(StoredFile file);
    Optional<StoredFile> findById(UUID id);
    void delete(UUID id);
    List<StoredFile> findByOwnerId(long ownerId);
}
