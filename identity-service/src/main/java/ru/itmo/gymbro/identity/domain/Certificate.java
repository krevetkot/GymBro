package ru.itmo.gymbro.identity.domain;

import java.time.Instant;
import java.util.UUID;

public class Certificate {
    private final Long id;
    private final long trainerId;
    private final long sportId;
    private final String fileUrl;
    private final UUID fileId;
    private CertificateStatus status;
    private Long reviewedBy;
    private final Instant createdAt;

    public Certificate(Long id, long trainerId, long sportId, String fileUrl, UUID fileId,
                       CertificateStatus status, Long reviewedBy, Instant createdAt) {
        if (trainerId <= 0 || sportId <= 0 || (fileId == null && (fileUrl == null || fileUrl.isBlank())))
            throw new IllegalArgumentException("Нужны пользователь, вид спорта и файл сертификата");
        if (status == null) throw new IllegalArgumentException("Статус обязателен");
        this.id = id;
        this.trainerId = trainerId;
        this.sportId = sportId;
        this.fileUrl = fileUrl == null ? null : fileUrl.trim();
        this.fileId = fileId;
        this.status = status;
        this.reviewedBy = reviewedBy;
        this.createdAt = createdAt == null ? Instant.now() : createdAt;
    }

    public static Certificate submit(long trainerId, long sportId, UUID fileId) {
        return new Certificate(null, trainerId, sportId, null, fileId, CertificateStatus.PENDING, null, Instant.now());
    }

    public Long getId() { return id; }
    public long getTrainerId() { return trainerId; }
    public long getSportId() { return sportId; }
    public String getFileUrl() { return fileUrl; }
    public UUID getFileId() { return fileId; }
    public CertificateStatus getStatus() { return status; }
    public Long getReviewedBy() { return reviewedBy; }
    public Instant getCreatedAt() { return createdAt; }
    public boolean isPending() { return status == CertificateStatus.PENDING; }
    public void approve(long adminId) { review(adminId, CertificateStatus.APPROVED); }
    public void reject(long adminId) { review(adminId, CertificateStatus.REJECTED); }

    private void review(long adminId, CertificateStatus decision) {
        if (!isPending()) throw new IllegalStateException("Сертификат уже рассмотрен");
        status = decision;
        reviewedBy = adminId;
    }
}
