package ru.itmo.gymbro.notification.application.port.in;

import java.time.Instant;
import java.util.UUID;
import ru.itmo.gymbro.notification.application.NotificationPage;
import ru.itmo.gymbro.notification.domain.Notification;

public interface NotificationUseCases {
    Notification receive(UUID eventId, long recipientId, String kind, long subjectId,
                         String message, Instant occurredAt);
    NotificationPage list(long recipientId, int page, int size);
    Notification markRead(long recipientId, long notificationId);
}
