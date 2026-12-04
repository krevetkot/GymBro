package ru.itmo.gymbro.identity.application.port.out;

import java.util.UUID;
import reactor.core.publisher.Mono;

/** Checks a file before it can be attached to a trainer certificate. */
public interface CertificateFileDirectory {
    Mono<Void> requireOwnedCertificate(UUID fileId, long ownerId);
}
