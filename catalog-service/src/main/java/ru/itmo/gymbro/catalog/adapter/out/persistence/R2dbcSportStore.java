package ru.itmo.gymbro.catalog.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.itmo.gymbro.catalog.application.port.out.SportStore;
import ru.itmo.gymbro.catalog.domain.Sport;
import ru.itmo.gymbro.catalog.repository.SportRepository;

@Repository
@RequiredArgsConstructor
class R2dbcSportStore implements SportStore {
    private final SportRepository repository;

    @Override public Mono<Boolean> existsByName(String name) { return repository.existsByName(name); }
    @Override public Mono<Sport> findById(long id) { return repository.findById(id).map(R2dbcSportStore::toDomain); }
    @Override public Flux<Sport> findAllBy(Pageable page) { return repository.findAllBy(page).map(R2dbcSportStore::toDomain); }
    @Override public Mono<Long> count() { return repository.count(); }
    @Override public Mono<Sport> save(Sport sport) {
        return repository.save(new ru.itmo.gymbro.catalog.model.Sport(sport.getId(), sport.getName()))
                .map(R2dbcSportStore::toDomain);
    }
    @Override public Mono<Void> delete(Sport sport) { return repository.deleteById(sport.getId()); }

    private static Sport toDomain(ru.itmo.gymbro.catalog.model.Sport entity) {
        return new Sport(entity.getId(), entity.getName());
    }
}
