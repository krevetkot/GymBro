package ru.itmo.gymbro.file.application;

import java.io.InputStream;
import java.io.IOException;
import java.io.PushbackInputStream;
import java.time.Instant;
import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ru.itmo.gymbro.events.EventMetadata;
import ru.itmo.gymbro.events.EventPublisher;
import ru.itmo.gymbro.events.FileDeleted;
import ru.itmo.gymbro.events.FileUploaded;
import ru.itmo.gymbro.file.application.port.in.FileUseCases;
import ru.itmo.gymbro.file.application.port.out.FileMetadataStore;
import ru.itmo.gymbro.file.application.port.out.ObjectStorage;
import ru.itmo.gymbro.file.domain.FilePurpose;
import ru.itmo.gymbro.file.domain.StoredFile;

@Service
public class FileService implements FileUseCases {
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "application/pdf");
    private final FileMetadataStore metadata;
    private final ObjectStorage storage;
    private final EventPublisher events;
    private final long maxBytes;

    public FileService(FileMetadataStore metadata, ObjectStorage storage, EventPublisher events,
                       @Value("${gymbro.files.max-bytes:10485760}") long maxBytes) {
        this.metadata = metadata;
        this.storage = storage;
        this.events = events;
        this.maxBytes = maxBytes;
    }

    @Override
    public StoredFile upload(long ownerId, FilePurpose purpose, String name, String contentType,
                             long size, InputStream content) {
        if (ownerId <= 0 || purpose == null || content == null || size <= 0 || size > maxBytes) {
            throw new IllegalArgumentException("Некорректный файл или превышен лимит размера");
        }
        if (!ALLOWED_TYPES.contains(contentType) ||
                (purpose == FilePurpose.PROFILE && !contentType.startsWith("image/"))) {
            throw new IllegalArgumentException("Тип файла не поддерживается");
        }
        String safeName = safeName(name);
        StoredFile file = new StoredFile(UUID.randomUUID(), ownerId, purpose, safeName,
                contentType, size, Instant.now());
        InputStream verified = verifiedContent(content, contentType);
        storage.put(file.id(), verified, size, contentType);
        StoredFile saved;
        try {
            saved = metadata.save(file);
        } catch (RuntimeException error) {
            storage.delete(file.id());
            throw error;
        }
        events.publish(new FileUploaded(EventMetadata.of(1), saved.id(), saved.ownerId(),
                saved.purpose().name()));
        return saved;
    }

    @Override
    public StoredFile metadata(UUID id, long actorId, boolean admin) {
        StoredFile file = metadata.findById(id).orElseThrow(FileNotFoundException::new);
        if (file.ownerId() != actorId && !admin) throw new FileAccessDeniedException();
        return file;
    }

    @Override
    public FileDownload download(UUID id, long actorId, boolean admin) {
        StoredFile file = metadata(id, actorId, admin);
        return new FileDownload(file, storage.get(id));
    }

    @Override
    public void delete(UUID id, long actorId, boolean admin) {
        StoredFile file = metadata(id, actorId, admin);
        metadata.delete(id);
        storage.delete(id);
        events.publish(new FileDeleted(EventMetadata.of(2), id, file.ownerId()));
    }

    public void deleteOwnedBy(long ownerId) {
        for (StoredFile file : metadata.findByOwnerId(ownerId)) {
            storage.delete(file.id());
            metadata.delete(file.id());
            events.publish(new FileDeleted(EventMetadata.of(2), file.id(), ownerId));
        }
    }

    private static String safeName(String name) {
        if (name == null) throw new IllegalArgumentException("Имя файла обязательно");
        String normalized = name.replace('\\', '/');
        normalized = normalized.substring(normalized.lastIndexOf('/') + 1)
                .replaceAll("[\\p{Cntrl}]", "").trim();
        if (normalized.isEmpty() || normalized.length() > 255) {
            throw new IllegalArgumentException("Некорректное имя файла");
        }
        return normalized;
    }

    private static InputStream verifiedContent(InputStream content, String type) {
        PushbackInputStream input = new PushbackInputStream(content, 8);
        try {
            byte[] header = input.readNBytes(8);
            input.unread(header);
            boolean valid = switch (type) {
                case "image/jpeg" -> header.length >= 3 &&
                        (header[0] & 0xff) == 0xff && (header[1] & 0xff) == 0xd8 && (header[2] & 0xff) == 0xff;
                case "image/png" -> Arrays.equals(header,
                        new byte[] {(byte) 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a});
                case "application/pdf" -> header.length >= 5 && header[0] == '%' && header[1] == 'P'
                        && header[2] == 'D' && header[3] == 'F' && header[4] == '-';
                default -> false;
            };
            if (!valid) throw new IllegalArgumentException("Содержимое файла не соответствует заявленному типу");
            return input;
        } catch (IOException error) {
            throw new IllegalArgumentException("Не удалось прочитать файл", error);
        }
    }
}
