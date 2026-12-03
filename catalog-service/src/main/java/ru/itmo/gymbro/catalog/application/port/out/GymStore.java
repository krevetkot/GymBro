package ru.itmo.gymbro.catalog.application.port.out;

import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.itmo.gymbro.catalog.domain.Gym;

public interface GymStore {
    Mono<Boolean> existsByCityAndAddress(String city, String address);
    Mono<Gym> findById(long id);
    Flux<Gym> findAllBy(Pageable pageable);
    Mono<Long> count();
    Mono<Gym> save(Gym gym);
    Mono<Void> delete(Gym gym);
}
