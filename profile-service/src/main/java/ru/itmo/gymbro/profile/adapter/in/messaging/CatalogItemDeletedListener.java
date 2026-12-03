package ru.itmo.gymbro.profile.adapter.in.messaging;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.itmo.gymbro.events.CatalogItemDeleted;
import ru.itmo.gymbro.events.Topics;
import ru.itmo.gymbro.profile.application.UserCleanupService;

@Component
class CatalogItemDeletedListener {
    private final UserCleanupService cleanup;

    CatalogItemDeletedListener(UserCleanupService cleanup) { this.cleanup = cleanup; }

    @KafkaListener(topics = Topics.CATALOG_EVENTS)
    void onItemDeleted(CatalogItemDeleted event) {
        switch (event.kind()) {
            case SPORT -> cleanup.removeSport(event.itemId());
            case GYM -> cleanup.removeGym(event.itemId());
        }
    }
}
