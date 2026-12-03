package ru.itmo.gymbro.catalog.application.port.out;

import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.itmo.gymbro.catalog.domain.Sport;

public interface SportStore {
    Mono<Boolean> existsByName(String name);
    Mono<Sport> findById(long id);
    Flux<Sport> findAllBy(Pageable pageable);
    Mono<Long> count();
    Mono<Sport> save(Sport sport);
    Mono<Void> delete(Sport sport);
}
