package ru.itmo.gymbro.catalog.adapter.out.persistence;

import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface GymRepository extends R2dbcRepository<GymEntity, Long> {

    public Mono<Boolean> existsByCityAndAddress(String city, String address);

    public Flux<GymEntity> findAllBy(Pageable pageable);
}
