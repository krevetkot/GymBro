package ru.itmo.gymbro.file.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import ru.itmo.gymbro.file.adapter.out.storage.StorageUnavailableException;
import ru.itmo.gymbro.file.application.FileAccessDeniedException;
import ru.itmo.gymbro.file.application.FileNotFoundException;

class FileErrorsTest {
    private final FileErrors errors = new FileErrors();

    @Test
    void mapsErrorsToHttpStatus() {
        assertThat(errors.missing(new FileNotFoundException()).getStatus()).isEqualTo(404);
        assertThat(errors.forbidden(new FileAccessDeniedException()).getStatus()).isEqualTo(403);
        assertThat(errors.invalid(new IllegalArgumentException("bad")).getStatus()).isEqualTo(400);
        assertThat(errors.unavailable(new StorageUnavailableException("down", new RuntimeException()))
                .getStatus()).isEqualTo(503);
    }
}
