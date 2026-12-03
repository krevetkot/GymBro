package ru.itmo.gymbro.notification.application.port.out;

import ru.itmo.gymbro.notification.domain.Notification;

public interface NotificationPush {
    void publish(Notification notification);
}
