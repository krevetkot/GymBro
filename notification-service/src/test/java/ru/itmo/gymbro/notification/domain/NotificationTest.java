package ru.itmo.gymbro.notification.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NotificationTest {
    private final Instant created = Instant.parse("2026-01-01T10:00:00Z");

    @Test
    void rejectsInvalidNotification() {
        assertThatThrownBy(() -> new Notification(null, null, 2, "MATCH_CREATED", 3,
                "new match", created, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Notification(null, UUID.randomUUID(), 0, "MATCH_CREATED", 3,
                "new match", created, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Notification(null, UUID.randomUUID(), 2, "", 3,
                "new match", created, null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void readKeepsOriginalTimestampOnSubsequentCalls() {
        Notification item = new Notification(10L, UUID.randomUUID(), 2, "MATCH_CREATED",
                3, "new match", created, null);
        Instant firstRead = created.plusSeconds(5);
        assertThat(item.read(firstRead).read(created.plusSeconds(10)).readAt()).isEqualTo(firstRead);
    }
}
