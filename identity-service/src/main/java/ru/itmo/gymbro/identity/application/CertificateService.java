package ru.itmo.gymbro.identity.application;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import ru.itmo.gymbro.events.CertificateReviewed;
import ru.itmo.gymbro.events.EventMetadata;
import ru.itmo.gymbro.events.EventPublisher;
import ru.itmo.gymbro.events.UserStateChanged;
import ru.itmo.gymbro.identity.application.port.in.CertificateUseCases;
import ru.itmo.gymbro.identity.application.port.out.CertificateFileDirectory;
import ru.itmo.gymbro.identity.application.port.out.CertificateStore;
import ru.itmo.gymbro.identity.application.port.out.UserStore;
import ru.itmo.gymbro.identity.domain.Certificate;
import ru.itmo.gymbro.identity.domain.CertificateStatus;
import ru.itmo.gymbro.identity.domain.Role;
import ru.itmo.gymbro.identity.domain.User;
import ru.itmo.gymbro.shared.api.ConflictException;
import ru.itmo.gymbro.shared.api.CurrentUserAccess;
import ru.itmo.gymbro.shared.api.ForbiddenException;
import ru.itmo.gymbro.shared.api.NotFoundException;
import ru.itmo.gymbro.shared.persistence.BlockingJpa;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class CertificateService implements CertificateUseCases {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "id");

    private final CertificateStore certificates;
    private final UserStore users;
    private final CurrentUserAccess access;
    private final BlockingJpa jpa;
    private final EventPublisher events;
    private final CertificateFileDirectory files;

    @Override
    public Mono<Certificate> submit(long sportId, UUID fileId) {
        return access.requireActiveUser().flatMap(userId -> files.requireOwnedCertificate(fileId, userId)
                .then(jpa.write(() -> {
                    User author = users.findByIdAndDeletedFalse(userId)
                            .orElseThrow(() -> new NotFoundException("Пользователь " + userId + " не найден"));
                    if (author.isAdmin()) {
                        throw new ForbiddenException("Администратору сертификат тренера не нужен");
                    }
                    if (certificates.existsByTrainerIdAndSportIdAndStatus(userId, sportId, CertificateStatus.PENDING)) {
                        throw new ConflictException("Сертификат по этому виду спорта уже ждёт проверки");
                    }
                    return certificates.save(Certificate.submit(userId, sportId, fileId));
                })));
    }

    @Override
    public Mono<Page<Certificate>> getMine(Pageable pageable) {
        return access.requireActiveUser()
                .flatMap(userId -> jpa.read(() -> certificates.findAllByTrainerId(userId, newestFirst(pageable))));
    }

    @Override
    public Mono<Page<Certificate>> getPage(CertificateStatus status, Pageable pageable) {
        return access.requireAdmin().then(jpa.read(() -> status == null
                ? certificates.findAll(newestFirst(pageable))
                : certificates.findAllByStatus(status, newestFirst(pageable))));
    }

    @Override
    public Mono<Certificate> approve(long certificateId) {
        return access.requireAdmin().flatMap(adminId -> jpa.write(() -> {
            Certificate certificate = pendingForUpdate(certificateId);
            User author = users.findByIdAndDeletedFalse(certificate.getTrainerId())
                    .filter(User::isActive)
                    .orElseThrow(() -> new ConflictException("Автор сертификата заблокирован или удалён"));
            certificate.approve(adminId);
            if (author.getRole() == Role.USER) {
                author.changeRole(Role.TRAINER);
                User promoted = users.save(author);
                events.publish(new UserStateChanged(EventMetadata.of(1), promoted.getId(),
                        promoted.isActive(), promoted.isDeleted(), promoted.getRole().name()));
            }
            Certificate saved = certificates.save(certificate);
            events.publish(new CertificateReviewed(EventMetadata.of(1), saved.getId(),
                    saved.getTrainerId(), true));
            return saved;
        }));
    }

    @Override
    public Mono<Certificate> reject(long certificateId) {
        return access.requireAdmin().flatMap(adminId -> jpa.write(() -> {
            Certificate certificate = pendingForUpdate(certificateId);
            certificate.reject(adminId);
            Certificate saved = certificates.save(certificate);
            events.publish(new CertificateReviewed(EventMetadata.of(1), saved.getId(),
                    saved.getTrainerId(), false));
            return saved;
        }));
    }

    private Certificate pendingForUpdate(long certificateId) {
        Certificate certificate = certificates.findByIdForUpdate(certificateId)
                .orElseThrow(() -> new NotFoundException("Сертификат " + certificateId + " не найден"));
        if (!certificate.isPending()) {
            throw new ConflictException("Сертификат уже рассмотрен");
        }
        return certificate;
    }

    private static Pageable newestFirst(Pageable pageable) {
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), NEWEST_FIRST);
    }
}
