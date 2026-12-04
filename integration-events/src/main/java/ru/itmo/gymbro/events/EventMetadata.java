package ru.itmo.gymbro.events;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record EventMetadata(UUID eventId, Instant occurredAt, long version) {

    public EventMetadata {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(occurredAt, "occurredAt");
    }

    public static EventMetadata of(long version) {
        return new EventMetadata(UUID.randomUUID(), Instant.now(), version);
    }
}
