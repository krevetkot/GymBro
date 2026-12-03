package ru.itmo.gymbro.events;

import java.util.UUID;

public record FileDeleted(EventMetadata metadata, UUID fileId, long ownerId)
        implements IntegrationEvent {
    @Override public String topic() { return Topics.FILE_EVENTS; }
    @Override public String key() { return fileId.toString(); }
}
