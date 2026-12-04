package ru.itmo.gymbro.identity.adapter.in.web.dto;

import ru.itmo.gymbro.identity.domain.Certificate;
import ru.itmo.gymbro.identity.domain.CertificateStatus;

import java.time.Instant;
import java.util.UUID;

public record CertificateResponse(
        long id,
        long trainerId,
        long sportId,
        String fileUrl,
        UUID fileId,
        CertificateStatus status,
        Long reviewedBy,
        Instant createdAt) {

    public static CertificateResponse from(Certificate certificate) {
        return new CertificateResponse(certificate.getId(), certificate.getTrainerId(), certificate.getSportId(),
                certificate.getFileUrl(), certificate.getFileId(), certificate.getStatus(), certificate.getReviewedBy(),
                certificate.getCreatedAt());
    }
}
