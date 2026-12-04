package ru.itmo.gymbro.profile.adapter.in.messaging;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.itmo.gymbro.events.IntegrationEvent;
import ru.itmo.gymbro.events.Topics;
import ru.itmo.gymbro.events.UserDeleted;
import ru.itmo.gymbro.profile.adapter.out.client.UserStateCache;
import ru.itmo.gymbro.profile.application.UserCleanupService;

@Component
class UserDeletedListener {
    private final UserCleanupService cleanup;
    private final UserStateCache cache;

    UserDeletedListener(UserCleanupService cleanup, UserStateCache cache) {
        this.cleanup = cleanup;
        this.cache = cache;
    }

    @KafkaListener(topics = Topics.USER_EVENTS, groupId = "profile-service-user-cleanup")
    void onUserEvent(IntegrationEvent event) {
        cache.onUserEvent(event);
        if (event instanceof UserDeleted deleted) cleanup.deleteProfile(deleted.userId());
    }
}
