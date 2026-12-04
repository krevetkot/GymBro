package ru.itmo.gymbro.catalog.adapter.out.persistence;

import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface GymRequestRepository extends R2dbcRepository<GymRequestEntity, Long> {

    @Query("SELECT * FROM gym_requests WHERE id = :id FOR UPDATE")
    public Mono<GymRequestEntity> findByIdForUpdate(long id);

    public Flux<GymRequestEntity> findAllBy(Pageable pageable);
}
