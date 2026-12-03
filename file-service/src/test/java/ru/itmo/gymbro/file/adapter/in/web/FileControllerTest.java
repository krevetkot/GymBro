package ru.itmo.gymbro.file.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import ru.itmo.gymbro.file.application.port.in.FileUseCases;
import ru.itmo.gymbro.file.domain.FilePurpose;
import ru.itmo.gymbro.file.domain.StoredFile;

class FileControllerTest {
    private final FileUseCases useCases = Mockito.mock(FileUseCases.class);
    private final FileController controller = new FileController(useCases);
    private final StoredFile file = new StoredFile(UUID.randomUUID(), 7, FilePurpose.PROFILE,
            "photo.png", "image/png", 8, Instant.parse("2026-01-01T00:00:00Z"));

    @Test
    void uploadPassesAuthenticatedOwnerAndReturnsLocation() throws Exception {
        byte[] bytes = {1, 2, 3};
        MockMultipartFile part = new MockMultipartFile("file", "photo.png", "image/png", bytes);
        when(useCases.upload(eq(7L), eq(FilePurpose.PROFILE), eq("photo.png"),
                eq("image/png"), eq(3L), any())).thenReturn(file);

        var response = controller.upload(token("7", "USER"), FilePurpose.PROFILE, part);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getHeaders().getLocation().toString()).isEqualTo("/api/v1/files/" + file.id());
        assertThat(response.getBody()).isEqualTo(file);
    }

    @Test
    void downloadStreamsContentWithSafeHeaders() throws Exception {
        byte[] bytes = {1, 2, 3};
        when(useCases.download(file.id(), 7, false)).thenReturn(
                new FileUseCases.FileDownload(file, new ByteArrayInputStream(bytes)));

        var response = controller.download(token("7", "USER"), file.id());
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        response.getBody().writeTo(output);

        assertThat(output.toByteArray()).isEqualTo(bytes);
        assertThat(response.getHeaders().getContentType().toString()).isEqualTo("image/png");
        assertThat(response.getHeaders().getContentLength()).isEqualTo(8);
        assertThat(response.getHeaders().getFirst(HttpHeaders.CONTENT_DISPOSITION))
                .contains("attachment").contains("photo.png");
    }

    @Test
    void metadataAndDeletePassAdminFlag() {
        when(useCases.metadata(file.id(), 9, true)).thenReturn(file);
        assertThat(controller.metadata(token("9", "ADMIN"), file.id())).isEqualTo(file);
        controller.delete(token("9", "ADMIN"), file.id());
        verify(useCases).delete(file.id(), 9, true);
    }

    @Test
    void rejectsInvalidTokenSubject() {
        assertThatThrownBy(() -> controller.metadata(token("invalid", "USER"), file.id()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> controller.metadata(token("0", "USER"), file.id()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static JwtAuthenticationToken token(String subject, String role) {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "HS256")
                .subject(subject).claim("role", role).build();
        return new JwtAuthenticationToken(jwt);
    }
}
