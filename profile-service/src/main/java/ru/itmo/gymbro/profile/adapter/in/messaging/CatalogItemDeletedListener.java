package ru.itmo.gymbro.profile.adapter.in.messaging;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.itmo.gymbro.events.CatalogItemDeleted;
import ru.itmo.gymbro.events.IntegrationEvent;
import ru.itmo.gymbro.events.Topics;
import ru.itmo.gymbro.profile.adapter.out.client.CatalogSnapshotCache;
import ru.itmo.gymbro.profile.application.UserCleanupService;

@Component
class CatalogItemDeletedListener {
    private final UserCleanupService cleanup;
    private final CatalogSnapshotCache cache;

    CatalogItemDeletedListener(UserCleanupService cleanup, CatalogSnapshotCache cache) {
        this.cleanup = cleanup;
        this.cache = cache;
    }

    @KafkaListener(topics = Topics.CATALOG_EVENTS, groupId = "profile-service-catalog-cleanup")
    void onCatalogEvent(IntegrationEvent event) {
        cache.onCatalogEvent(event);
        if (event instanceof CatalogItemDeleted deleted) {
            switch (deleted.kind()) {
                case SPORT -> cleanup.removeSport(deleted.itemId());
                case GYM -> cleanup.removeGym(deleted.itemId());
            }
        }
    }
}
