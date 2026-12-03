package ru.itmo.gymbro.notification.application;

public class NotificationNotFoundException extends RuntimeException {
    public NotificationNotFoundException(long id) {
        super("Уведомление " + id + " не найдено");
    }
}
