package ru.itmo.gymbro.notification.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import ru.itmo.gymbro.notification.domain.Notification;

class JpaNotificationStoreTest {
    private final NotificationJpaRepository repository = Mockito.mock(NotificationJpaRepository.class);
    private final JpaNotificationStore store = new JpaNotificationStore(repository);
    private final Notification item = new Notification(10L, UUID.randomUUID(), 2, "MATCH_CREATED",
            3, "У вас новый мэтч", Instant.parse("2026-01-01T10:00:00Z"), null);

    @Test
    void repeatedEventReturnsExistingNotificationWithoutInsert() {
        when(repository.findByEventIdAndRecipientId(item.eventId(), 2))
                .thenReturn(Optional.of(new NotificationEntity(item)));

        assertThat(store.insertIfAbsent(item)).isEqualTo(item);
        verify(repository, never()).save(any());
    }

    @Test
    void newEventPersistsAllNotificationFields() {
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        assertThat(store.insertIfAbsent(item)).isEqualTo(item);
        assertThat(store.save(item)).isEqualTo(item);
    }

    @Test
    void listsOnlyRequestedRecipientInNewestFirstOrder() {
        ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
        when(repository.findAllByRecipientId(org.mockito.ArgumentMatchers.eq(2L), any()))
                .thenReturn(new PageImpl<>(java.util.List.of(new NotificationEntity(item))));

        var result = store.findByRecipient(2, 1, 10);

        assertThat(result.items()).containsExactly(item);
        assertThat(result.total()).isEqualTo(1);
        verify(repository).findAllByRecipientId(org.mockito.ArgumentMatchers.eq(2L), pageable.capture());
        assertThat(pageable.getValue().getPageNumber()).isEqualTo(1);
        assertThat(pageable.getValue().getSort().getOrderFor("createdAt").isDescending()).isTrue();
    }

    @Test
    void lookupScopesIdToRecipient() {
        when(repository.findByIdAndRecipientId(10, 2))
                .thenReturn(Optional.of(new NotificationEntity(item)));
        assertThat(store.findByIdAndRecipient(10, 2)).contains(item);
        assertThat(store.findByIdAndRecipient(10, 3)).isEmpty();
    }
}
