package ru.itmo.gymbro.profile.adapter.out.client;

import org.junit.jupiter.api.Test;
import ru.itmo.gymbro.events.CatalogItemChanged;
import ru.itmo.gymbro.events.CatalogItemDeleted;
import ru.itmo.gymbro.events.EventMetadata;
import ru.itmo.gymbro.profile.application.port.out.GymSnapshot;
import ru.itmo.gymbro.profile.application.port.out.SportSnapshot;
import ru.itmo.gymbro.shared.api.NotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CatalogSnapshotCacheTest {
    @Test
    void appliesUpdatesAndDeletionWithoutRemoteRead() {
        CatalogSnapshotCache cache = new CatalogSnapshotCache();
        assertThat(cache.sport(1)).isEmpty();
        cache.onCatalogEvent(new CatalogItemChanged(EventMetadata.of(1), CatalogItemDeleted.Kind.SPORT,
                1, "Бег", null, null));
        cache.onCatalogEvent(new CatalogItemChanged(EventMetadata.of(2), CatalogItemDeleted.Kind.GYM,
                2, "Зал", "Москва", "Ленина, 1"));

        assertThat(cache.sport(1)).contains(new SportSnapshot(1, "Бег"));
        assertThat(cache.gym(2)).contains(new GymSnapshot(2, "Зал", "Москва", "Ленина, 1"));

        cache.onCatalogEvent(new CatalogItemDeleted(EventMetadata.of(3), CatalogItemDeleted.Kind.SPORT, 1));
        assertThatThrownBy(() -> cache.sport(1)).isInstanceOf(NotFoundException.class);
    }
}
