package ru.itmo.gymbro.file.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;
import java.util.List;
import org.springframework.stereotype.Repository;
import ru.itmo.gymbro.file.application.port.out.FileMetadataStore;
import ru.itmo.gymbro.file.domain.StoredFile;

@Repository
class JpaFileMetadataStore implements FileMetadataStore {
    private final FileJpaRepository repository;

    JpaFileMetadataStore(FileJpaRepository repository) { this.repository = repository; }

    @Override public StoredFile save(StoredFile file) {
        return repository.save(new FileEntity(file)).toDomain();
    }

    @Override public Optional<StoredFile> findById(UUID id) {
        return repository.findById(id).map(FileEntity::toDomain);
    }

    @Override public void delete(UUID id) { repository.deleteById(id); }

    @Override public List<StoredFile> findByOwnerId(long ownerId) {
        return repository.findByOwnerId(ownerId).stream().map(FileEntity::toDomain).toList();
    }
}
