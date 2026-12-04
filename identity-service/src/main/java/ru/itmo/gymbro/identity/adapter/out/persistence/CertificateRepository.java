package ru.itmo.gymbro.identity.adapter.out.persistence;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import ru.itmo.gymbro.identity.domain.CertificateStatus;

import java.util.Optional;

public interface CertificateRepository extends JpaRepository<CertificateEntity, Long> {

    public Page<CertificateEntity> findAllByTrainerId(long trainerId, Pageable pageable);

    public Page<CertificateEntity> findAllByStatus(CertificateStatus status, Pageable pageable);

    public boolean existsByTrainerIdAndSportIdAndStatus(long trainerId, long sportId, CertificateStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT certificate FROM CertificateEntity certificate WHERE certificate.id = :id")
    public Optional<CertificateEntity> findByIdForUpdate(long id);
}
