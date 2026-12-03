package ru.itmo.gymbro.events;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Общая часть конверта события.
 *
 * @param eventId    уникален для каждого события, по нему потребитель отбрасывает повторы
 * @param occurredAt момент изменения у владельца данных
 * @param version    версия состояния в конверте. Для текущих учебных обработчиков она
 *                   справочная: порядок изменений одного объекта задаёт ключ партиции Kafka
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
