package ru.itmo.gymbro.catalog.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.itmo.gymbro.catalog.application.port.out.GymRequestStore;
import ru.itmo.gymbro.catalog.domain.GymRequest;
import ru.itmo.gymbro.catalog.domain.RequestStatus;
import ru.itmo.gymbro.catalog.repository.GymRequestRepository;

@Repository
@RequiredArgsConstructor
class R2dbcGymRequestStore implements GymRequestStore {
    private final GymRequestRepository repository;

    @Override public Mono<GymRequest> findByIdForUpdate(long id) {
        return repository.findByIdForUpdate(id).map(R2dbcGymRequestStore::toDomain);
    }
    @Override public Flux<GymRequest> findAllBy(Pageable page) {
        return repository.findAllBy(page).map(R2dbcGymRequestStore::toDomain);
    }
    @Override public Mono<Long> count() { return repository.count(); }
    @Override public Mono<GymRequest> save(GymRequest request) {
        return repository.save(new ru.itmo.gymbro.catalog.model.GymRequest(
                request.getId(), request.getAuthorId(), request.getName(), request.getCity(),
                request.getAddress(),
                ru.itmo.gymbro.catalog.model.RequestStatus.valueOf(request.getStatus().name()),
                request.getReviewedBy(), request.getGymId(), request.getCreatedAt()))
                .map(R2dbcGymRequestStore::toDomain);
    }

    private static GymRequest toDomain(ru.itmo.gymbro.catalog.model.GymRequest entity) {
        return new GymRequest(entity.getId(), entity.getAuthorId(), entity.getName(), entity.getCity(),
                entity.getAddress(), RequestStatus.valueOf(entity.getStatus().name()),
                entity.getReviewedBy(), entity.getGymId(), entity.getCreatedAt());
    }
}
