package ru.itmo.gymbro.notification.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import ru.itmo.gymbro.notification.domain.Notification;

class NotificationStreamTest {
    @Test
    void supportsIndependentSubscriptionsAndCleanup() {
        NotificationStream stream = new NotificationStream();
        var first = stream.subscribe(2);
        var second = stream.subscribe(3);
        Notification item = new Notification(10L, UUID.randomUUID(), 2, "MATCH_CREATED",
                3, "У вас новый мэтч", Instant.parse("2026-01-01T10:00:00Z"), null);

        stream.publish(item);
        first.complete();
        stream.publish(item);
        second.complete();

        assertThat(first).isNotSameAs(second);
    }
}
