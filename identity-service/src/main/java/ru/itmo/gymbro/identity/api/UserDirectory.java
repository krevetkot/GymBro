package ru.itmo.gymbro.identity.api;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Set;

public interface UserDirectory {

    public Mono<UserSnapshot> getSnapshot(long id);

    /** Кто из перечисленных пользователей активен: существует, не удалён и не заблокирован. */
    public Flux<Long> activeUserIds(Set<Long> ids);

    /** Кто из перечисленных пользователей — тренер с подтверждённым сертификатом (роль TRAINER). */
    public Flux<Long> trainerIds(Set<Long> ids);
}
