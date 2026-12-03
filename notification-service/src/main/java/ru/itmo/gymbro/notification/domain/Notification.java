package ru.itmo.gymbro.notification.domain;

import java.time.Instant;
import java.util.UUID;

public record Notification(Long id, UUID eventId, long recipientId, String kind,
                           long subjectId, String message, Instant createdAt, Instant readAt) {
    public Notification {
        if (eventId == null || recipientId <= 0 || subjectId <= 0 || kind == null || kind.isBlank()
                || message == null || message.isBlank() || createdAt == null) {
            throw new IllegalArgumentException("Некорректное уведомление");
        }
    }

    public Notification read(Instant time) {
        return new Notification(id, eventId, recipientId, kind, subjectId, message,
                createdAt, readAt == null ? time : readAt);
    }
}
