package ru.itmo.gymbro.file.application.port.in;

import java.io.InputStream;
import java.util.UUID;
import ru.itmo.gymbro.file.domain.FilePurpose;
import ru.itmo.gymbro.file.domain.StoredFile;

public interface FileUseCases {
    StoredFile upload(long ownerId, FilePurpose purpose, String name, String contentType,
                      long size, InputStream content);
    StoredFile metadata(UUID id, long actorId, boolean admin);
    FileDownload download(UUID id, long actorId, boolean admin);
    void delete(UUID id, long actorId, boolean admin);

    record FileDownload(StoredFile metadata, InputStream content) {}
}
