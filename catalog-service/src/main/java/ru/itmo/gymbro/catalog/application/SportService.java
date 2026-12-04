package ru.itmo.gymbro.catalog.application;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import ru.itmo.gymbro.catalog.application.port.in.SportUseCases;
import ru.itmo.gymbro.catalog.application.port.out.SportStore;
import ru.itmo.gymbro.catalog.domain.Sport;
import ru.itmo.gymbro.events.CatalogItemChanged;
import ru.itmo.gymbro.events.CatalogItemDeleted;
import ru.itmo.gymbro.events.EventMetadata;
import ru.itmo.gymbro.events.EventPublisher;
import ru.itmo.gymbro.shared.api.ConflictException;
import ru.itmo.gymbro.shared.api.CurrentUserAccess;
import ru.itmo.gymbro.shared.api.NotFoundException;

import java.util.Set;

@Service
@RequiredArgsConstructor
class SportService implements SportUseCases {

    private final SportStore sports;
    private final CurrentUserAccess access;
    private final EventPublisher events;

    @Override
    public Mono<Sport> create(String name) {
        return access.requireAdmin()
                .then(Mono.fromCallable(() -> Sport.of(name)))
                .flatMap(candidate -> sports.existsByName(candidate.getName())
                        .flatMap(exists -> exists
                                ? Mono.error(new ConflictException("Вид спорта с таким названием уже существует"))
                                : sports.save(candidate)))
                .doOnNext(saved -> events.publish(new CatalogItemChanged(EventMetadata.of(1),
                        CatalogItemDeleted.Kind.SPORT, saved.getId(), saved.getName(), null, null)));
    }

    @Override
    public Mono<Sport> getById(long id) {
        return sports.findById(id)
                .switchIfEmpty(Mono.error(() -> new NotFoundException("Вид спорта " + id + " не найден")));
    }

    @Override
    public Mono<Page<Sport>> getPage(Pageable pageable) {
        return CatalogPagination.page(pageable, Set.of("id", "name"), sports::findAllBy, sports.count());
    }

    @Override
    public Mono<Void> delete(long id) {
        return access.requireAdmin()
                .then(Mono.defer(() -> getById(id)))
                .flatMap(sport -> sports.delete(sport)
                        .then(Mono.fromRunnable(() -> events.publish(new CatalogItemDeleted(
                                EventMetadata.of(1), CatalogItemDeleted.Kind.SPORT, id)))));
    }
}
