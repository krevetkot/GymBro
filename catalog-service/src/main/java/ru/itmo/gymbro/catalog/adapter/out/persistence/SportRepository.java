package ru.itmo.gymbro.catalog.adapter.out.persistence;

import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface SportRepository extends R2dbcRepository<SportEntity, Long> {

    public Mono<Boolean> existsByName(String name);

    public Flux<SportEntity> findAllBy(Pageable pageable);
}
