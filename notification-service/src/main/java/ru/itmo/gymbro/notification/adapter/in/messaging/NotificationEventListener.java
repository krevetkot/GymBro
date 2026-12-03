package ru.itmo.gymbro.notification.adapter.in.messaging;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.itmo.gymbro.events.CertificateReviewed;
import ru.itmo.gymbro.events.GymRequestReviewed;
import ru.itmo.gymbro.events.MatchCreated;
import ru.itmo.gymbro.events.Topics;
import ru.itmo.gymbro.notification.application.port.in.NotificationUseCases;
import ru.itmo.gymbro.notification.application.port.out.NotificationPush;

@Component
class NotificationEventListener {
    private final NotificationUseCases notifications;
    private final NotificationPush stream;

    NotificationEventListener(NotificationUseCases notifications, NotificationPush stream) {
        this.notifications = notifications;
        this.stream = stream;
    }

    @KafkaListener(topics = Topics.MATCH_EVENTS)
    void onMatch(MatchCreated event) {
        stream.publish(notifications.receive(event.metadata().eventId(), event.user1Id(), "MATCH_CREATED",
                event.matchId(), "У вас новый мэтч", event.metadata().occurredAt()));
        stream.publish(notifications.receive(event.metadata().eventId(), event.user2Id(), "MATCH_CREATED",
                event.matchId(), "У вас новый мэтч", event.metadata().occurredAt()));
    }

    @KafkaListener(topics = Topics.CERTIFICATE_EVENTS)
    void onCertificate(CertificateReviewed event) {
        stream.publish(notifications.receive(event.metadata().eventId(), event.trainerId(),
                event.approved() ? "CERTIFICATE_APPROVED" : "CERTIFICATE_REJECTED",
                event.certificateId(), event.approved() ? "Сертификат одобрен" : "Сертификат отклонён",
                event.metadata().occurredAt()));
    }

    @KafkaListener(topics = Topics.GYM_REQUEST_EVENTS)
    void onGymRequest(GymRequestReviewed event) {
        stream.publish(notifications.receive(event.metadata().eventId(), event.authorId(),
                event.approved() ? "GYM_REQUEST_APPROVED" : "GYM_REQUEST_REJECTED",
                event.requestId(), event.approved() ? "Заявка на зал одобрена" : "Заявка на зал отклонена",
                event.metadata().occurredAt()));
    }
}
