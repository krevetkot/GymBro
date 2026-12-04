package ru.itmo.gymbro.catalog.application;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Mono;
import ru.itmo.gymbro.catalog.application.port.in.GymRequestUseCases;
import ru.itmo.gymbro.catalog.application.port.out.GymRequestStore;
import ru.itmo.gymbro.catalog.application.port.out.GymStore;
import ru.itmo.gymbro.catalog.domain.GymRequest;
import ru.itmo.gymbro.events.CatalogItemChanged;
import ru.itmo.gymbro.events.CatalogItemDeleted;
import ru.itmo.gymbro.events.EventMetadata;
import ru.itmo.gymbro.events.EventPublisher;
import ru.itmo.gymbro.events.GymRequestReviewed;
import ru.itmo.gymbro.shared.api.ConflictException;
import ru.itmo.gymbro.shared.api.CurrentUserAccess;
import ru.itmo.gymbro.shared.api.NotFoundException;

import java.util.Set;

@Service
@RequiredArgsConstructor
class GymRequestService implements GymRequestUseCases {

    private final GymRequestStore requests;
    private final GymStore gyms;
    private final CurrentUserAccess access;
    private final TransactionalOperator transaction;
    private final EventPublisher events;

    @Override
    public Mono<GymRequest> submit(String name, String city, String address) {
        return access.requireActiveUser()
                .map(authorId -> GymRequest.submit(authorId, name, city, address))
                .flatMap(request -> requireAddressIsFree(request).then(Mono.defer(() -> requests.save(request))));
    }

    @Override
    public Mono<Page<GymRequest>> getPage(Pageable pageable) {
        return access.requireAdmin().then(Mono.defer(() -> CatalogPagination.page(pageable,
                Set.of("id", "authorId", "name", "city", "address", "status", "createdAt"),
                requests::findAllBy, requests.count())));
    }

    @Override
    public Mono<GymRequest> approve(long requestId) {
        return access.requireAdmin().flatMap(adminId -> pendingRequestForUpdate(requestId)
                .flatMap(request -> requireAddressIsFree(request)
                        .then(Mono.defer(() -> gyms.save(request.toGym())))
                        .flatMap(gym -> {
                            request.approve(adminId, gym.getId());
                            return requests.save(request);
                        }))
                .as(transaction::transactional)
                .doOnSuccess(saved -> {
                    events.publish(new GymRequestReviewed(EventMetadata.of(1),
                            saved.getId(), saved.getAuthorId(), true));
                    events.publish(new CatalogItemChanged(EventMetadata.of(1), CatalogItemDeleted.Kind.GYM,
                            saved.getGymId(), saved.getName(), saved.getCity(), saved.getAddress()));
                }));
    }

    @Override
    public Mono<GymRequest> reject(long requestId) {
        return access.requireAdmin().flatMap(adminId -> pendingRequestForUpdate(requestId)
                .flatMap(request -> {
                    request.reject(adminId);
                    return requests.save(request);
                })
                .as(transaction::transactional)
                .doOnSuccess(saved -> events.publish(new GymRequestReviewed(EventMetadata.of(1),
                        saved.getId(), saved.getAuthorId(), false))));
    }

    private Mono<GymRequest> pendingRequestForUpdate(long requestId) {
        return requests.findByIdForUpdate(requestId)
                .switchIfEmpty(Mono.error(() -> new NotFoundException("Заявка " + requestId + " не найдена")))
                .flatMap(request -> request.isPending()
                        ? Mono.just(request)
                        : Mono.error(new ConflictException("Заявка уже рассмотрена")));
    }

    private Mono<Void> requireAddressIsFree(GymRequest request) {
        return gyms.existsByCityAndAddress(request.getCity(), request.getAddress())
                .flatMap(exists -> exists
                        ? Mono.error(new ConflictException("Зал по этому адресу уже есть в каталоге"))
                        : Mono.empty());
    }
}
