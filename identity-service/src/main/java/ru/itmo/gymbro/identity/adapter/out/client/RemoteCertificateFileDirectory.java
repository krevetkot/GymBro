package ru.itmo.gymbro.identity.adapter.out.client;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeoutException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import reactor.core.publisher.Mono;
import ru.itmo.gymbro.identity.application.port.out.CertificateFileDirectory;
import ru.itmo.gymbro.shared.api.DependencyUnavailableException;
import ru.itmo.gymbro.shared.api.ForbiddenException;
import ru.itmo.gymbro.shared.api.NotFoundException;
import ru.itmo.gymbro.shared.api.UnauthorizedException;

@Component
public class RemoteCertificateFileDirectory implements CertificateFileDirectory {
    private static final Duration TIMEOUT = Duration.ofSeconds(3);
    private final WebClient client;

    @Autowired
    public RemoteCertificateFileDirectory(
            @Value("${gymbro.files.url:http://localhost:8087}") String baseUrl) {
        this(WebClient.builder(), baseUrl);
    }

    RemoteCertificateFileDirectory(WebClient.Builder builder, String baseUrl) {
        client = builder.baseUrl(baseUrl).build();
    }

    @Override
    public Mono<Void> requireOwnedCertificate(UUID fileId, long ownerId) {
        if (fileId == null || ownerId <= 0) {
            return Mono.error(new IllegalArgumentException("Некорректный идентификатор файла"));
        }
        return ReactiveSecurityContextHolder.getContext()
                .map(context -> context.getAuthentication())
                .filter(JwtAuthenticationToken.class::isInstance)
                .cast(JwtAuthenticationToken.class)
                .map(authentication -> authentication.getToken().getTokenValue())
                .switchIfEmpty(Mono.error(new UnauthorizedException("Требуется Bearer-токен")))
                .flatMap(token -> client.get().uri("/api/v1/files/{id}/meta", fileId)
                        .headers(headers -> headers.setBearerAuth(token))
                        .retrieve()
                        .onStatus(status -> status.value() == 404,
                                response -> Mono.error(new NotFoundException("Файл сертификата не найден")))
                        .onStatus(status -> status.value() == 403,
                                response -> Mono.error(new ForbiddenException("Файл принадлежит другому пользователю")))
                        .onStatus(status -> status.isError(),
                                response -> Mono.error(new DependencyUnavailableException("Сервис файлов недоступен")))
                        .bodyToMono(FileSnapshot.class)
                        .switchIfEmpty(Mono.error(new DependencyUnavailableException("Сервис файлов вернул пустой ответ")))
                        .timeout(TIMEOUT)
                        .onErrorMap(error -> error instanceof WebClientRequestException || error instanceof TimeoutException,
                                error -> new DependencyUnavailableException("Сервис файлов недоступен", error)))
                .flatMap(file -> {
                    if (!fileId.equals(file.id()) || file.ownerId() != ownerId) {
                        return Mono.error(new ForbiddenException("Файл принадлежит другому пользователю"));
                    }
                    if (!"CERTIFICATE".equals(file.purpose())) {
                        return Mono.error(new IllegalArgumentException("Файл загружен не как сертификат"));
                    }
                    return Mono.empty();
                });
    }

    private record FileSnapshot(UUID id, long ownerId, String purpose) {}
}
