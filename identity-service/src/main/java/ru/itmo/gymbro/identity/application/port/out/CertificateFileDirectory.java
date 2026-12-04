package ru.itmo.gymbro.identity.application.port.out;

import java.util.UUID;
import reactor.core.publisher.Mono;

public interface CertificateFileDirectory {
    Mono<Void> requireOwnedCertificate(UUID fileId, long ownerId);
}
