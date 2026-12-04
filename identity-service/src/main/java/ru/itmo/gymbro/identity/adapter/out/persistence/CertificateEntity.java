package ru.itmo.gymbro.identity.adapter.out.persistence;

import ru.itmo.gymbro.identity.domain.CertificateStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "certificates")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CertificateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Positive
    private long trainerId;

    @Positive
    private long sportId;

    @Size(max = 500)
    private String fileUrl;

    private UUID fileId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private CertificateStatus status;

    private Long reviewedBy;

    @NotNull
    private Instant createdAt;

    private CertificateEntity(long trainerId, long sportId, String fileUrl) {
        if (trainerId <= 0 || sportId <= 0) {
            throw new IllegalArgumentException("Идентификаторы пользователя и вида спорта должны быть положительными");
        }
        if (fileUrl == null || fileUrl.isBlank()) {
            throw new IllegalArgumentException("Ссылка на файл сертификата обязательна");
        }
        this.trainerId = trainerId;
        this.sportId = sportId;
        this.fileUrl = fileUrl.trim();
        this.status = CertificateStatus.PENDING;
        this.createdAt = Instant.now();
    }

    public static CertificateEntity submit(long trainerId, long sportId, String fileUrl) {
        return new CertificateEntity(trainerId, sportId, fileUrl);
    }

    public static CertificateEntity submit(long trainerId, long sportId, UUID fileId) {
        if (trainerId <= 0 || sportId <= 0 || fileId == null) {
            throw new IllegalArgumentException("Нужны пользователь, вид спорта и файл сертификата");
        }
        CertificateEntity certificate = new CertificateEntity();
        certificate.trainerId = trainerId;
        certificate.sportId = sportId;
        certificate.fileId = fileId;
        certificate.status = CertificateStatus.PENDING;
        certificate.createdAt = Instant.now();
        return certificate;
    }

    public boolean isPending() {
        return status == CertificateStatus.PENDING;
    }

    public void approve(long adminId) {
        review(adminId, CertificateStatus.APPROVED);
    }

    public void reject(long adminId) {
        review(adminId, CertificateStatus.REJECTED);
    }

    private void review(long adminId, CertificateStatus decision) {
        if (!isPending()) {
            throw new IllegalStateException("Сертификат уже рассмотрен");
        }
        this.status = decision;
        this.reviewedBy = adminId;
    }
}
