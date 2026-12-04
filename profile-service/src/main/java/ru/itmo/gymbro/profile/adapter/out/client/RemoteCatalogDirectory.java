package ru.itmo.gymbro.profile.adapter.out.client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.itmo.gymbro.profile.application.port.out.CatalogDirectory;
import ru.itmo.gymbro.profile.application.port.out.GymSnapshot;
import ru.itmo.gymbro.profile.application.port.out.SportSnapshot;

import static ru.itmo.gymbro.shared.client.RemoteCalls.call;

@Component
@RequiredArgsConstructor
class RemoteCatalogDirectory implements CatalogDirectory {

    private static final String SERVICE = "каталога";

    private final CatalogClient client;
    private final CatalogSnapshotCache cache;

    @Override
    public SportSnapshot getSport(long id) {
        return cache.sport(id).orElseGet(() -> {
            SportSnapshot sport = call(SERVICE, "Вид спорта " + id + " не найден", () -> client.getSport(id));
            cache.remember(sport);
            return sport;
        });
    }

    @Override
    public GymSnapshot getGym(long id) {
        return cache.gym(id).orElseGet(() -> {
            GymSnapshot gym = call(SERVICE, "Зал " + id + " не найден", () -> client.getGym(id));
            cache.remember(gym);
            return gym;
        });
    }
}
