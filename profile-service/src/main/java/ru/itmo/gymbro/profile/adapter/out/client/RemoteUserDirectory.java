package ru.itmo.gymbro.profile.adapter.out.client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.itmo.gymbro.profile.application.port.out.UserDirectory;
import ru.itmo.gymbro.profile.application.port.out.UserSnapshot;

import java.util.Set;

import static ru.itmo.gymbro.shared.client.RemoteCalls.call;

@Component
@RequiredArgsConstructor
class RemoteUserDirectory implements UserDirectory {

    private static final String SERVICE = "пользователей";

    private final IdentityClient client;
    private final UserStateCache cache;

    @Override
    public UserSnapshot getSnapshot(long id) {
        UserSnapshot snapshot = call(SERVICE, "Пользователь " + id + " не найден", () -> client.getSnapshot(id));
        cache.remember(snapshot);
        return snapshot;
    }

    @Override
    public Set<Long> trainerIds(Set<Long> ids) {
        if (ids.isEmpty()) {
            return Set.of();
        }
        return cache.trainerIds(ids, missing -> call(SERVICE, "Список тренеров не найден",
                () -> client.trainerIds(missing)));
    }
}
