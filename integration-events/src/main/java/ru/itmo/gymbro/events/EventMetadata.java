package ru.itmo.gymbro.events;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Общая часть конверта события.
 *
 * @param eventId    уникален для каждого события, по нему потребитель отбрасывает повторы
 * @param occurredAt момент изменения у владельца данных
 * @param version    версия агрегата после изменения; реплика применяет событие, только если
 *                   его версия больше сохранённой, поэтому порядок и повторы не ломают данные
 */
public record EventMetadata(UUID eventId, Instant occurredAt, long version) {

    public EventMetadata {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(occurredAt, "occurredAt");
    }

    public static EventMetadata of(long version) {
        return new EventMetadata(UUID.randomUUID(), Instant.now(), version);
    }
}
