package ru.itmo.gymbro.identity.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;

@Schema(example = "{\"sportId\":1,\"fileId\":\"a4dbeb0b-9aec-4730-9c2c-c6c6d6d96a6a\"}")
public record SubmitCertificateRequest(
        @NotNull @Positive Long sportId,
        @Schema(description = "UUID заранее загруженного файла с purpose=CERTIFICATE")
        @NotNull UUID fileId) {
}
