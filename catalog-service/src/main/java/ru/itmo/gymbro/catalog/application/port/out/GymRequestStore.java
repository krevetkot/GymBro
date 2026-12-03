package ru.itmo.gymbro.catalog.application.port.out;

import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.itmo.gymbro.catalog.domain.GymRequest;

public interface GymRequestStore {
    Mono<GymRequest> findByIdForUpdate(long id);
    Flux<GymRequest> findAllBy(Pageable pageable);
    Mono<Long> count();
    Mono<GymRequest> save(GymRequest request);
}
