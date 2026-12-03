package ru.itmo.gymbro.notification.application;

import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.gymbro.notification.application.port.in.NotificationUseCases;
import ru.itmo.gymbro.notification.application.port.out.NotificationStore;
import ru.itmo.gymbro.notification.domain.Notification;

@Service
public class NotificationService implements NotificationUseCases {
    private final NotificationStore store;

    public NotificationService(NotificationStore store) {
        this.store = store;
    }

    @Transactional
    @Override
    public Notification receive(UUID eventId, long recipientId, String kind, long subjectId,
                                String message, Instant occurredAt) {
        return store.insertIfAbsent(new Notification(null, eventId, recipientId, kind,
                subjectId, message, occurredAt, null));
    }

    @Override
    @Transactional(readOnly = true)
    public NotificationPage list(long recipientId, int page, int size) {
        return store.findByRecipient(recipientId, page, size);
    }

    @Override
    @Transactional
    public Notification markRead(long recipientId, long notificationId) {
        Notification item = store.findByIdAndRecipient(notificationId, recipientId)
                .orElseThrow(() -> new NotificationNotFoundException(notificationId));
        return item.readAt() == null ? store.save(item.read(Instant.now())) : item;
    }
}
