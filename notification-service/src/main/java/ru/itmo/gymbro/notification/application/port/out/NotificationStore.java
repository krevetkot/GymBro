package ru.itmo.gymbro.notification.application.port.out;

import java.util.Optional;
import ru.itmo.gymbro.notification.application.NotificationPage;
import ru.itmo.gymbro.notification.domain.Notification;

public interface NotificationStore {
    Notification insertIfAbsent(Notification notification);
    NotificationPage findByRecipient(long recipientId, int page, int size);
    Optional<Notification> findByIdAndRecipient(long id, long recipientId);
    Notification save(Notification notification);
}
