package ru.itmo.gymbro.catalog.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ru.itmo.gymbro.catalog.application.port.out.GymStore;
import ru.itmo.gymbro.catalog.domain.Gym;
import ru.itmo.gymbro.catalog.repository.GymRepository;

@Repository
@RequiredArgsConstructor
class R2dbcGymStore implements GymStore {
    private final GymRepository repository;

    @Override public Mono<Boolean> existsByCityAndAddress(String city, String address) {
        return repository.existsByCityAndAddress(city, address);
    }
    @Override public Mono<Gym> findById(long id) { return repository.findById(id).map(R2dbcGymStore::toDomain); }
    @Override public Flux<Gym> findAllBy(Pageable page) { return repository.findAllBy(page).map(R2dbcGymStore::toDomain); }
    @Override public Mono<Long> count() { return repository.count(); }
    @Override public Mono<Gym> save(Gym gym) {
        return repository.save(new ru.itmo.gymbro.catalog.model.Gym(
                gym.getId(), gym.getName(), gym.getCity(), gym.getAddress()))
                .map(R2dbcGymStore::toDomain);
    }
    @Override public Mono<Void> delete(Gym gym) { return repository.deleteById(gym.getId()); }

    private static Gym toDomain(ru.itmo.gymbro.catalog.model.Gym entity) {
        return new Gym(entity.getId(), entity.getName(), entity.getCity(), entity.getAddress());
    }
}
