package ru.itmo.gymbro.identity.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import ru.itmo.gymbro.identity.application.port.out.CertificateStore;
import ru.itmo.gymbro.identity.domain.Certificate;
import ru.itmo.gymbro.identity.domain.CertificateStatus;
import ru.itmo.gymbro.identity.repository.CertificateRepository;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaCertificateStore implements CertificateStore {
    private final CertificateRepository repository;

    @Override public Page<Certificate> findAll(Pageable pageable) { return repository.findAll(pageable).map(JpaCertificateStore::toDomain); }
    @Override public Page<Certificate> findAllByTrainerId(long trainerId, Pageable pageable) {
        return repository.findAllByTrainerId(trainerId, pageable).map(JpaCertificateStore::toDomain);
    }
    @Override public Page<Certificate> findAllByStatus(CertificateStatus status, Pageable pageable) {
        return repository.findAllByStatus(status, pageable).map(JpaCertificateStore::toDomain);
    }
    @Override public boolean existsByTrainerIdAndSportIdAndStatus(long trainerId, long sportId, CertificateStatus status) {
        return repository.existsByTrainerIdAndSportIdAndStatus(trainerId, sportId, status);
    }
    @Override public Optional<Certificate> findByIdForUpdate(long id) {
        return repository.findByIdForUpdate(id).map(JpaCertificateStore::toDomain);
    }

    @Override public Certificate save(Certificate certificate) {
        ru.itmo.gymbro.identity.model.Certificate entity;
        if (certificate.getId() == null) {
            entity = certificate.getFileId() != null
                    ? ru.itmo.gymbro.identity.model.Certificate.submit(certificate.getTrainerId(), certificate.getSportId(), certificate.getFileId())
                    : ru.itmo.gymbro.identity.model.Certificate.submit(certificate.getTrainerId(), certificate.getSportId(), certificate.getFileUrl());
        } else {
            entity = repository.findById(certificate.getId()).orElseThrow();
            if (certificate.getStatus() == CertificateStatus.APPROVED) entity.approve(certificate.getReviewedBy());
            if (certificate.getStatus() == CertificateStatus.REJECTED) entity.reject(certificate.getReviewedBy());
        }
        return toDomain(repository.save(entity));
    }

    private static Certificate toDomain(ru.itmo.gymbro.identity.model.Certificate entity) {
        return new Certificate(entity.getId(), entity.getTrainerId(), entity.getSportId(),
                entity.getFileUrl(), entity.getFileId(), entity.getStatus(), entity.getReviewedBy(), entity.getCreatedAt());
    }
}
