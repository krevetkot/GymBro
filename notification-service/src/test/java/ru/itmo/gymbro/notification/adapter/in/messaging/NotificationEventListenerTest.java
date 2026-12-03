package ru.itmo.gymbro.notification.adapter.in.messaging;

import static org.mockito.Mockito.verify;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import ru.itmo.gymbro.events.CertificateReviewed;
import ru.itmo.gymbro.events.EventMetadata;
import ru.itmo.gymbro.events.GymRequestReviewed;
import ru.itmo.gymbro.events.MatchCreated;
import ru.itmo.gymbro.notification.application.port.in.NotificationUseCases;
import ru.itmo.gymbro.notification.application.port.out.NotificationPush;

class NotificationEventListenerTest {
    private final NotificationUseCases service = Mockito.mock(NotificationUseCases.class);
    private final NotificationPush push = Mockito.mock(NotificationPush.class);
    private final NotificationEventListener listener = new NotificationEventListener(service, push);
    private final EventMetadata metadata = new EventMetadata(UUID.randomUUID(),
            Instant.parse("2026-01-01T10:00:00Z"), 1);

    @Test
    void matchNotifiesBothParticipants() {
        listener.onMatch(new MatchCreated(metadata, 30, 2, 5));

        verify(service).receive(metadata.eventId(), 2, "MATCH_CREATED", 30,
                "У вас новый мэтч", metadata.occurredAt());
        verify(service).receive(metadata.eventId(), 5, "MATCH_CREATED", 30,
                "У вас новый мэтч", metadata.occurredAt());
    }

    @Test
    void reviewEventsNotifyTheirOwners() {
        listener.onCertificate(new CertificateReviewed(metadata, 10, 2, false));
        listener.onGymRequest(new GymRequestReviewed(metadata, 20, 5, true));

        verify(service).receive(metadata.eventId(), 2, "CERTIFICATE_REJECTED", 10,
                "Сертификат отклонён", metadata.occurredAt());
        verify(service).receive(metadata.eventId(), 5, "GYM_REQUEST_APPROVED", 20,
                "Заявка на зал одобрена", metadata.occurredAt());
    }
}
