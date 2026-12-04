package ru.itmo.gymbro.profile.adapter.out.client;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import ru.itmo.gymbro.events.IntegrationEvent;
import ru.itmo.gymbro.events.UserDeleted;
import ru.itmo.gymbro.events.UserStateChanged;
import ru.itmo.gymbro.profile.application.port.out.Role;
import ru.itmo.gymbro.profile.application.port.out.UserSnapshot;

@Component
public class UserStateCache {
    private record State(boolean deleted, Role role) { }
    private final Map<Long, State> users = new ConcurrentHashMap<>();

    public void onUserEvent(IntegrationEvent event) {
        if (event instanceof UserStateChanged changed) {
            users.put(changed.userId(), new State(changed.deleted(), Role.valueOf(changed.role())));
        }
        if (event instanceof UserDeleted deleted) users.put(deleted.userId(), new State(true, Role.USER));
    }

    void remember(UserSnapshot user) { users.putIfAbsent(user.id(), new State(false, user.role())); }

    public Set<Long> trainerIds(Set<Long> ids, Function<Set<Long>, Set<Long>> fallback) {
        Set<Long> unknown = ids.stream().filter(id -> !users.containsKey(id)).collect(Collectors.toSet());
        if (!unknown.isEmpty()) {
            Set<Long> fetched = fallback.apply(unknown);
            unknown.forEach(id -> users.putIfAbsent(id,
                    new State(false, fetched.contains(id) ? Role.TRAINER : Role.USER)));
        }
        return ids.stream().filter(id -> {
            State state = users.get(id);
            return state != null && !state.deleted() && state.role() == Role.TRAINER;
        }).collect(Collectors.toSet());
    }

    void clear() { users.clear(); }
}
