package ru.itmo.gymbro.file.application.port.out;

import java.io.InputStream;
import java.util.UUID;

public interface ObjectStorage {
    void put(UUID id, InputStream content, long size, String contentType);
    InputStream get(UUID id);
    void delete(UUID id);
}
