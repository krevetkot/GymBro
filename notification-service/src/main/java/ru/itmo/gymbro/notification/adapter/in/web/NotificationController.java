package ru.itmo.gymbro.notification.adapter.in.web;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.itmo.gymbro.notification.application.port.in.NotificationUseCases;
import ru.itmo.gymbro.notification.application.NotificationPage;
import ru.itmo.gymbro.notification.domain.Notification;

@RestController
@RequestMapping("/api/v1/notifications")
class NotificationController {
    private final NotificationUseCases notifications;
    private final NotificationStream stream;

    NotificationController(NotificationUseCases notifications, NotificationStream stream) {
        this.notifications = notifications;
        this.stream = stream;
    }

    @GetMapping("/me")
    ResponseEntity<List<Notification>> list(JwtAuthenticationToken jwt,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        if (page < 0 || size < 1 || size > 50) throw new IllegalArgumentException("page или size вне допустимого диапазона");
        NotificationPage result = notifications.list(userId(jwt), page, size);
        return ResponseEntity.ok().header("X-Total-Count", Long.toString(result.total()))
                .body(result.items());
    }

    @PostMapping("/{id}/read")
    Notification markRead(JwtAuthenticationToken jwt, @PathVariable long id) {
        return notifications.markRead(userId(jwt), id);
    }

    @GetMapping(path = "/stream", produces = "text/event-stream")
    SseEmitter stream(JwtAuthenticationToken jwt) {
        return stream.subscribe(userId(jwt));
    }

    private static long userId(JwtAuthenticationToken jwt) {
        try {
            long id = Long.parseLong(jwt.getToken().getSubject());
            if (id > 0) return id;
        } catch (NumberFormatException ignored) {
            // A malformed subject is rejected below.
        }
        throw new IllegalArgumentException("Некорректный субъект токена");
    }
}
