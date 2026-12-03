package ru.itmo.gymbro.notification.application;

import java.util.List;
import ru.itmo.gymbro.notification.domain.Notification;

public record NotificationPage(List<Notification> items, long total) {}
