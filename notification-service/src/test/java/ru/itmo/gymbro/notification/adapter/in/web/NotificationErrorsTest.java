package ru.itmo.gymbro.notification.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import ru.itmo.gymbro.notification.application.NotificationNotFoundException;

class NotificationErrorsTest {
    private final NotificationErrors errors = new NotificationErrors();

    @Test
    void mapsMissingAndInvalidInputToProblemDetails() {
        assertThat(errors.missing(new NotificationNotFoundException(10)).getStatus())
                .isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(errors.invalid(new IllegalArgumentException("bad")).getStatus())
                .isEqualTo(HttpStatus.BAD_REQUEST.value());
    }
}
