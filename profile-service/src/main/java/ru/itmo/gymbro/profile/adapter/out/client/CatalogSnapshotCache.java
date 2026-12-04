package ru.itmo.gymbro.profile.adapter.out.client;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import ru.itmo.gymbro.events.CatalogItemChanged;
import ru.itmo.gymbro.events.CatalogItemDeleted;
import ru.itmo.gymbro.events.IntegrationEvent;
import ru.itmo.gymbro.profile.application.port.out.GymSnapshot;
import ru.itmo.gymbro.profile.application.port.out.SportSnapshot;
import ru.itmo.gymbro.shared.api.NotFoundException;

@Component
public class CatalogSnapshotCache {
    private record Entry<T>(T value, boolean deleted) { }
    private final Map<Long, Entry<SportSnapshot>> sports = new ConcurrentHashMap<>();
    private final Map<Long, Entry<GymSnapshot>> gyms = new ConcurrentHashMap<>();

    public void onCatalogEvent(IntegrationEvent event) {
        if (event instanceof CatalogItemChanged changed) {
            if (changed.kind() == CatalogItemDeleted.Kind.SPORT) {
                sports.put(changed.itemId(), new Entry<>(new SportSnapshot(changed.itemId(), changed.name()), false));
            } else {
                gyms.put(changed.itemId(), new Entry<>(new GymSnapshot(changed.itemId(), changed.name(),
                        changed.city(), changed.address()), false));
            }
        }
        if (event instanceof CatalogItemDeleted deleted) {
            if (deleted.kind() == CatalogItemDeleted.Kind.SPORT) sports.put(deleted.itemId(), new Entry<>(null, true));
            else gyms.put(deleted.itemId(), new Entry<>(null, true));
        }
    }

    public Optional<SportSnapshot> sport(long id) {
        Entry<SportSnapshot> entry = sports.get(id);
        if (entry == null) return Optional.empty();
        if (entry.deleted()) throw new NotFoundException("Вид спорта " + id + " не найден");
        return Optional.of(entry.value());
    }

    public Optional<GymSnapshot> gym(long id) {
        Entry<GymSnapshot> entry = gyms.get(id);
        if (entry == null) return Optional.empty();
        if (entry.deleted()) throw new NotFoundException("Зал " + id + " не найден");
        return Optional.of(entry.value());
    }

    void remember(SportSnapshot sport) { sports.putIfAbsent(sport.id(), new Entry<>(sport, false)); }
    void remember(GymSnapshot gym) { gyms.putIfAbsent(gym.id(), new Entry<>(gym, false)); }
    void clear() { sports.clear(); gyms.clear(); }
}
