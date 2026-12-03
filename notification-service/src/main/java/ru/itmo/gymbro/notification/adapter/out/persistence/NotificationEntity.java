package ru.itmo.gymbro.notification.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import ru.itmo.gymbro.notification.domain.Notification;

@Entity
@Table(name = "notifications")
class NotificationEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(nullable = false)
    UUID eventId;
    @Column(nullable = false)
    long recipientId;
    @Column(nullable = false, length = 40)
    String kind;
    @Column(nullable = false)
    long subjectId;
    @Column(nullable = false, length = 300)
    String message;
    @Column(nullable = false)
    Instant createdAt;
    Instant readAt;

    protected NotificationEntity() {}

    NotificationEntity(Notification item) {
        id = item.id();
        eventId = item.eventId();
        recipientId = item.recipientId();
        kind = item.kind();
        subjectId = item.subjectId();
        message = item.message();
        createdAt = item.createdAt();
        readAt = item.readAt();
    }

    Notification toDomain() {
        return new Notification(id, eventId, recipientId, kind, subjectId, message, createdAt, readAt);
    }
}
