package ru.itmo.gymbro.profile.adapter.out.client;

import java.util.Set;
import org.junit.jupiter.api.Test;
import ru.itmo.gymbro.events.EventMetadata;
import ru.itmo.gymbro.events.UserDeleted;
import ru.itmo.gymbro.events.UserStateChanged;

import static org.assertj.core.api.Assertions.assertThat;

class UserStateCacheTest {
    @Test
    void tracksTrainerRoleAndDeletionWithFallbackForUnknownUsers() {
        UserStateCache cache = new UserStateCache();
        cache.onUserEvent(new UserStateChanged(EventMetadata.of(1), 1, true, false, "TRAINER"));
        cache.onUserEvent(new UserStateChanged(EventMetadata.of(1), 2, true, false, "USER"));
        cache.onUserEvent(new UserDeleted(EventMetadata.of(2), 3));

        Set<Long> trainers = cache.trainerIds(Set.of(1L, 2L, 3L, 4L), missing -> {
            assertThat(missing).containsExactly(4L);
            return Set.of(4L);
        });

        assertThat(trainers).containsExactlyInAnyOrder(1L, 4L);
    }
}
