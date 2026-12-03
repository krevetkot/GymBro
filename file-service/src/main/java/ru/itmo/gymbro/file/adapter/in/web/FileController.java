package ru.itmo.gymbro.file.adapter.in.web;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import ru.itmo.gymbro.file.application.port.in.FileUseCases;
import ru.itmo.gymbro.file.domain.FilePurpose;
import ru.itmo.gymbro.file.domain.StoredFile;

@RestController
@RequestMapping("/api/v1/files")
class FileController {
    private final FileUseCases files;

    FileController(FileUseCases files) { this.files = files; }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseEntity<StoredFile> upload(JwtAuthenticationToken jwt,
            @RequestParam FilePurpose purpose, @RequestPart("file") MultipartFile part) throws IOException {
        StoredFile saved;
        try (InputStream input = part.getInputStream()) {
            saved = files.upload(userId(jwt), purpose, part.getOriginalFilename(),
                    part.getContentType(), part.getSize(), input);
        }
        return ResponseEntity.created(URI.create("/api/v1/files/" + saved.id())).body(saved);
    }

    @GetMapping("/{id}/meta")
    StoredFile metadata(JwtAuthenticationToken jwt, @PathVariable UUID id) {
        return files.metadata(id, userId(jwt), admin(jwt));
    }

    @GetMapping("/{id}")
    ResponseEntity<StreamingResponseBody> download(JwtAuthenticationToken jwt, @PathVariable UUID id) {
        FileUseCases.FileDownload download = files.download(id, userId(jwt), admin(jwt));
        StreamingResponseBody body = output -> {
            try (InputStream input = download.content()) {
                input.transferTo(output);
            }
        };
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(download.metadata().contentType()))
                .contentLength(download.metadata().sizeBytes())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(download.metadata().originalName(), StandardCharsets.UTF_8).build().toString())
                .body(body);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(JwtAuthenticationToken jwt, @PathVariable UUID id) {
        files.delete(id, userId(jwt), admin(jwt));
    }

    private static long userId(JwtAuthenticationToken jwt) {
        try {
            long id = Long.parseLong(jwt.getToken().getSubject());
            if (id > 0) return id;
        } catch (NumberFormatException ignored) {
            // Rejected below.
        }
        throw new IllegalArgumentException("Некорректный субъект токена");
    }

    private static boolean admin(JwtAuthenticationToken jwt) {
        return "ADMIN".equals(jwt.getToken().getClaimAsString("role"));
    }
}
