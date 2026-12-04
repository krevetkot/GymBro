package ru.itmo.gymbro.catalog.application;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import ru.itmo.gymbro.catalog.application.port.in.CatalogDirectory;
import ru.itmo.gymbro.catalog.application.port.in.GymSnapshot;
import ru.itmo.gymbro.catalog.application.port.in.GymUseCases;
import ru.itmo.gymbro.catalog.application.port.in.SportSnapshot;
import ru.itmo.gymbro.catalog.application.port.in.SportUseCases;

@Service
@RequiredArgsConstructor
class CatalogDirectoryService implements CatalogDirectory {

    private final SportUseCases sports;
    private final GymUseCases gyms;

    @Override
    public Mono<SportSnapshot> getSport(long id) {
        return sports.getById(id).map(sport -> new SportSnapshot(sport.getId(), sport.getName()));
    }

    @Override
    public Mono<GymSnapshot> getGym(long id) {
        return gyms.getById(id)
                .map(gym -> new GymSnapshot(gym.getId(), gym.getName(), gym.getCity(), gym.getAddress()));
    }
}
