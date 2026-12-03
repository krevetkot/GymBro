package ru.itmo.gymbro.profile.adapter.in.messaging;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.itmo.gymbro.events.Topics;
import ru.itmo.gymbro.events.UserDeleted;
import ru.itmo.gymbro.profile.application.UserCleanupService;

@Component
class UserDeletedListener {
    private final UserCleanupService cleanup;

    UserDeletedListener(UserCleanupService cleanup) { this.cleanup = cleanup; }

    @KafkaListener(topics = Topics.USER_EVENTS)
    void onUserDeleted(UserDeleted event) { cleanup.deleteProfile(event.userId()); }
}
