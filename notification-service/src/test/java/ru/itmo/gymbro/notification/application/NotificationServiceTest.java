package ru.itmo.gymbro.notification.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.any;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itmo.gymbro.notification.application.port.out.NotificationStore;
import ru.itmo.gymbro.notification.domain.Notification;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {
    @Mock NotificationStore store;
    @InjectMocks NotificationService service;

    @Test
    void cannotReadNotificationOwnedByAnotherUser() {
        when(store.findByIdAndRecipient(10, 2)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.markRead(2, 10))
                .isInstanceOf(NotificationNotFoundException.class);

        verify(store, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void readingAlreadyReadNotificationKeepsOriginalTime() {
        Instant firstRead = Instant.parse("2026-01-01T10:00:00Z");
        Notification item = new Notification(10L, UUID.randomUUID(), 2, "MATCH_CREATED",
                3, "У вас новый мэтч", firstRead.minusSeconds(60), firstRead);
        when(store.findByIdAndRecipient(10, 2)).thenReturn(Optional.of(item));

        assertThat(service.markRead(2, 10).readAt()).isEqualTo(firstRead);
        verify(store, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void receivesAndListsNotificationsThroughStore() {
        UUID eventId = UUID.randomUUID();
        Instant time = Instant.parse("2026-01-01T10:00:00Z");
        Notification item = new Notification(10L, eventId, 2, "MATCH_CREATED", 3,
                "У вас новый мэтч", time, null);
        when(store.insertIfAbsent(any())).thenReturn(item);
        NotificationPage page = new NotificationPage(java.util.List.of(item), 1);
        when(store.findByRecipient(2, 0, 20)).thenReturn(page);

        assertThat(service.receive(eventId, 2, "MATCH_CREATED", 3, "У вас новый мэтч", time)).isEqualTo(item);
        assertThat(service.list(2, 0, 20)).isEqualTo(page);
    }

    @Test
    void marksUnreadNotificationOnce() {
        Notification item = new Notification(10L, UUID.randomUUID(), 2, "MATCH_CREATED",
                3, "У вас новый мэтч", Instant.parse("2026-01-01T10:00:00Z"), null);
        when(store.findByIdAndRecipient(10, 2)).thenReturn(Optional.of(item));
        when(store.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Notification read = service.markRead(2, 10);

        assertThat(read.readAt()).isNotNull();
        verify(store).save(read);
    }
}
