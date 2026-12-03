package ru.itmo.gymbro.notification.adapter.in.web;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import ru.itmo.gymbro.notification.domain.Notification;
import ru.itmo.gymbro.notification.application.port.out.NotificationPush;

@Component
public class NotificationStream implements NotificationPush {
    private final ConcurrentHashMap<Long, Set<SseEmitter>> clients = new ConcurrentHashMap<>();

    public SseEmitter subscribe(long recipientId) {
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L);
        clients.computeIfAbsent(recipientId, ignored -> ConcurrentHashMap.newKeySet()).add(emitter);
        Runnable remove = () -> remove(recipientId, emitter);
        emitter.onCompletion(remove);
        emitter.onTimeout(remove);
        emitter.onError(ignored -> remove.run());
        return emitter;
    }

    @Override
    public void publish(Notification notification) {
        for (SseEmitter emitter : clients.getOrDefault(notification.recipientId(), Set.of())) {
            try {
                emitter.send(SseEmitter.event().name("notification").id(notification.id().toString())
                        .data(notification));
            } catch (IOException error) {
                remove(notification.recipientId(), emitter);
                emitter.completeWithError(error);
            } catch (IllegalStateException error) {
                remove(notification.recipientId(), emitter);
            }
        }
    }

    private void remove(long recipientId, SseEmitter emitter) {
        Set<SseEmitter> current = clients.get(recipientId);
        if (current != null) {
            current.remove(emitter);
            if (current.isEmpty()) clients.remove(recipientId, current);
        }
    }
}
