package ru.itmo.gymbro.file.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import ru.itmo.gymbro.file.domain.FilePurpose;
import ru.itmo.gymbro.file.domain.StoredFile;

@Entity
@Table(name = "stored_files")
class FileEntity {
    @Id UUID id;
    @Column(nullable = false) long ownerId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32) FilePurpose purpose;
    @Column(nullable = false, length = 255) String originalName;
    @Column(nullable = false, length = 100) String contentType;
    @Column(nullable = false) long sizeBytes;
    @Column(nullable = false) Instant createdAt;

    protected FileEntity() {}

    FileEntity(StoredFile file) {
        id = file.id();
        ownerId = file.ownerId();
        purpose = file.purpose();
        originalName = file.originalName();
        contentType = file.contentType();
        sizeBytes = file.sizeBytes();
        createdAt = file.createdAt();
    }

    StoredFile toDomain() {
        return new StoredFile(id, ownerId, purpose, originalName, contentType, sizeBytes, createdAt);
    }
}
