package ru.itmo.gymbro.catalog.application.port.out;

import reactor.core.publisher.Mono;

import java.util.Set;

public interface UserDirectory {

    public Mono<UserSnapshot> getSnapshot(long id);
}
