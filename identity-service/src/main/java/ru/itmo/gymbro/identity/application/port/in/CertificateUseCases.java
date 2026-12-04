package ru.itmo.gymbro.identity.application.port.in;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Mono;
import java.util.UUID;
import ru.itmo.gymbro.identity.domain.Certificate;
import ru.itmo.gymbro.identity.domain.CertificateStatus;

public interface CertificateUseCases {

    public Mono<Certificate> submit(long sportId, UUID fileId);

    public Mono<Page<Certificate>> getMine(Pageable pageable);

    public Mono<Page<Certificate>> getPage(CertificateStatus status, Pageable pageable);

    public Mono<Certificate> approve(long certificateId);

    public Mono<Certificate> reject(long certificateId);
}
