package ru.itmo.gymbro.matching.adapter.out.client;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import ru.itmo.gymbro.events.IntegrationEvent;
import ru.itmo.gymbro.events.UserDeleted;
import ru.itmo.gymbro.events.UserStateChanged;
import ru.itmo.gymbro.matching.application.port.out.UserSnapshot;

@Component
public class UserStateCache {
    private final Map<Long, Boolean> active = new ConcurrentHashMap<>();

    public void onUserEvent(IntegrationEvent event) {
        if (event instanceof UserStateChanged changed) active.put(changed.userId(), changed.active());
        if (event instanceof UserDeleted deleted) active.put(deleted.userId(), false);
    }

    void remember(UserSnapshot user) { active.putIfAbsent(user.id(), user.active()); }

    Set<Long> activeIds(Set<Long> ids, Function<Set<Long>, Set<Long>> fallback) {
        Set<Long> unknown = ids.stream().filter(id -> !active.containsKey(id)).collect(Collectors.toSet());
        if (!unknown.isEmpty()) {
            Set<Long> fetched = fallback.apply(unknown);
            unknown.forEach(id -> active.putIfAbsent(id, fetched.contains(id)));
        }
        return ids.stream().filter(id -> Boolean.TRUE.equals(active.get(id)))
                .collect(Collectors.toSet());
    }

    void clear() { active.clear(); }
}
