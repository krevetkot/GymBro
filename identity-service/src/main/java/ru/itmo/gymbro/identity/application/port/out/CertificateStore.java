package ru.itmo.gymbro.identity.application.port.out;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.itmo.gymbro.identity.domain.Certificate;
import ru.itmo.gymbro.identity.domain.CertificateStatus;

import java.util.Optional;

public interface CertificateStore {
    Page<Certificate> findAll(Pageable pageable);
    Page<Certificate> findAllByTrainerId(long trainerId, Pageable pageable);
    Page<Certificate> findAllByStatus(CertificateStatus status, Pageable pageable);
    boolean existsByTrainerIdAndSportIdAndStatus(long trainerId, long sportId, CertificateStatus status);
    Optional<Certificate> findByIdForUpdate(long id);
    Certificate save(Certificate certificate);
}
