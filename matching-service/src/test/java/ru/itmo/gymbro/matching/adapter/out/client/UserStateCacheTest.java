package ru.itmo.gymbro.matching.adapter.out.client;

import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import ru.itmo.gymbro.events.EventMetadata;
import ru.itmo.gymbro.events.UserDeleted;
import ru.itmo.gymbro.events.UserStateChanged;

import static org.assertj.core.api.Assertions.assertThat;

class UserStateCacheTest {
    @Test
    void usesEventsForKnownUsersAndRemoteLookupOnlyForUnknownUsers() {
        UserStateCache cache = new UserStateCache();
        cache.onUserEvent(new UserStateChanged(EventMetadata.of(1), 1, true, false, "USER"));
        cache.onUserEvent(new UserDeleted(EventMetadata.of(2), 2));
        AtomicInteger remoteCalls = new AtomicInteger();

        Set<Long> active = cache.activeIds(Set.of(1L, 2L, 3L), missing -> {
            remoteCalls.incrementAndGet();
            assertThat(missing).containsExactly(3L);
            return Set.of(3L);
        });

        assertThat(active).containsExactlyInAnyOrder(1L, 3L);
        assertThat(remoteCalls).hasValue(1);
        assertThat(cache.activeIds(Set.of(1L, 2L), missing -> {
            throw new AssertionError("remote lookup must not run for known users");
        })).containsExactly(1L);
    }
}
