package ru.itmo.gymbro.identity.application.port.in;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Set;

public interface UserDirectory {

    public Mono<UserSnapshot> getSnapshot(long id);

    public Flux<Long> activeUserIds(Set<Long> ids);

    public Flux<Long> trainerIds(Set<Long> ids);
}
