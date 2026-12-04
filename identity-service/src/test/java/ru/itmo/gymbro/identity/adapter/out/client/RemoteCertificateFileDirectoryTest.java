package ru.itmo.gymbro.identity.adapter.out.client;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import ru.itmo.gymbro.shared.api.DependencyUnavailableException;
import ru.itmo.gymbro.shared.api.ForbiddenException;
import ru.itmo.gymbro.shared.api.NotFoundException;
import ru.itmo.gymbro.shared.api.UnauthorizedException;

class RemoteCertificateFileDirectoryTest {
    private final UUID id = UUID.randomUUID();

    @Test
    void acceptsOwnedCertificateAndForwardsJwt() {
        AtomicReference<ClientRequest> request = new AtomicReference<>();
        var files = directory(HttpStatus.OK, json(7, "CERTIFICATE"), request);

        StepVerifier.create(files.requireOwnedCertificate(id, 7).contextWrite(authenticated()))
                .verifyComplete();

        assertThat(request.get().url().toString()).endsWith("/api/v1/files/" + id + "/meta");
        assertThat(request.get().headers().getFirst("Authorization")).isEqualTo("Bearer test-token");
    }

    @Test
    void rejectsWrongOwnerOrPurpose() {
        var otherOwner = directory(HttpStatus.OK, json(8, "CERTIFICATE"), null);
        var wrongPurpose = directory(HttpStatus.OK, json(7, "PROFILE"), null);

        StepVerifier.create(otherOwner.requireOwnedCertificate(id, 7).contextWrite(authenticated()))
                .expectError(ForbiddenException.class).verify();
        StepVerifier.create(wrongPurpose.requireOwnedCertificate(id, 7).contextWrite(authenticated()))
                .expectError(IllegalArgumentException.class).verify();
    }

    @Test
    void mapsMissingForbiddenAndUnavailableResponses() {
        StepVerifier.create(directory(HttpStatus.NOT_FOUND, "", null)
                        .requireOwnedCertificate(id, 7).contextWrite(authenticated()))
                .expectError(NotFoundException.class).verify();
        StepVerifier.create(directory(HttpStatus.FORBIDDEN, "", null)
                        .requireOwnedCertificate(id, 7).contextWrite(authenticated()))
                .expectError(ForbiddenException.class).verify();
        StepVerifier.create(directory(HttpStatus.SERVICE_UNAVAILABLE, "", null)
                        .requireOwnedCertificate(id, 7).contextWrite(authenticated()))
                .expectError(DependencyUnavailableException.class).verify();
    }

    @Test
    void requiresAuthenticationBeforeRemoteCall() {
        StepVerifier.create(directory(HttpStatus.OK, json(7, "CERTIFICATE"), null)
                        .requireOwnedCertificate(id, 7))
                .expectError(UnauthorizedException.class).verify();
    }

    private RemoteCertificateFileDirectory directory(HttpStatus status, String body,
            AtomicReference<ClientRequest> request) {
        WebClient.Builder builder = WebClient.builder().exchangeFunction(call -> {
            if (request != null) request.set(call);
            return Mono.just(ClientResponse.create(status).header("Content-Type", "application/json")
                    .body(body).build());
        });
        return new RemoteCertificateFileDirectory(builder, "http://file-service:8087");
    }

    private String json(long ownerId, String purpose) {
        return "{\"id\":\"%s\",\"ownerId\":%d,\"purpose\":\"%s\"}"
                .formatted(id, ownerId, purpose);
    }

    private static reactor.util.context.Context authenticated() {
        Jwt jwt = Jwt.withTokenValue("test-token").header("alg", "HS256")
                .subject("7").claim("role", "USER").build();
        return ReactiveSecurityContextHolder.withAuthentication(new JwtAuthenticationToken(jwt));
    }
}
