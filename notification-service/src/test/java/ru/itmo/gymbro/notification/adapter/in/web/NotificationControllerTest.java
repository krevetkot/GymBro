package ru.itmo.gymbro.notification.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.itmo.gymbro.notification.application.NotificationPage;
import ru.itmo.gymbro.notification.application.port.in.NotificationUseCases;
import ru.itmo.gymbro.notification.domain.Notification;

class NotificationControllerTest {
    private final NotificationUseCases useCases = Mockito.mock(NotificationUseCases.class);
    private final NotificationStream stream = Mockito.mock(NotificationStream.class);
    private final NotificationController controller = new NotificationController(useCases, stream);
    private final Notification item = new Notification(10L, UUID.randomUUID(), 2,
            "MATCH_CREATED", 3, "У вас новый мэтч", Instant.parse("2026-01-01T10:00:00Z"), null);

    @Test
    void listUsesJwtSubjectAndReturnsTotalCount() {
        when(useCases.list(2, 0, 20)).thenReturn(new NotificationPage(List.of(item), 1));

        var response = controller.list(jwt("2"), 0, 20);

        assertThat(response.getHeaders().getFirst("X-Total-Count")).isEqualTo("1");
        assertThat(response.getBody()).containsExactly(item);
    }

    @Test
    void readAndStreamAreLimitedToCurrentSubject() {
        when(useCases.markRead(2, 10)).thenReturn(item);
        SseEmitter emitter = new SseEmitter();
        when(stream.subscribe(2)).thenReturn(emitter);

        assertThat(controller.markRead(jwt("2"), 10)).isEqualTo(item);
        assertThat(controller.stream(jwt("2"))).isSameAs(emitter);
        verify(useCases).markRead(2, 10);
    }

    @Test
    void invalidPaginationAndSubjectAreRejected() {
        assertThatThrownBy(() -> controller.list(jwt("2"), -1, 20))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> controller.list(jwt("2"), 0, 51))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> controller.list(jwt("bad"), 0, 20))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> controller.list(jwt("0"), 0, 20))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static JwtAuthenticationToken jwt(String subject) {
        Jwt token = Jwt.withTokenValue("token").header("alg", "HS256")
                .subject(subject).build();
        return new JwtAuthenticationToken(token);
    }
}
