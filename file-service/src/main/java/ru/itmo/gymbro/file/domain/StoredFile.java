package ru.itmo.gymbro.file.domain;

import java.time.Instant;
import java.util.UUID;

public record StoredFile(UUID id, long ownerId, FilePurpose purpose, String originalName,
                         String contentType, long sizeBytes, Instant createdAt) {
    public StoredFile {
        if (id == null || ownerId <= 0 || purpose == null || originalName == null || originalName.isBlank()
                || contentType == null || contentType.isBlank() || sizeBytes <= 0 || createdAt == null) {
            throw new IllegalArgumentException("Некорректные метаданные файла");
        }
    }
}
