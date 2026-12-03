package ru.itmo.gymbro.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

class KafkaEventPublisher implements EventPublisher {
    private static final Logger log = LoggerFactory.getLogger(KafkaEventPublisher.class);
    private final KafkaTemplate<Object, Object> kafka;

    KafkaEventPublisher(KafkaTemplate<Object, Object> kafka) { this.kafka = kafka; }

    @Override
    public void publish(IntegrationEvent event) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override public void afterCommit() { send(event); }
            });
        } else {
            send(event);
        }
    }

    private void send(IntegrationEvent event) {
        try {
            kafka.send(event.topic(), event.key(), event).whenComplete((result, error) -> {
                if (error != null) {
                    log.error("Failed to publish {} to {} with key {}", event.getClass().getSimpleName(),
                            event.topic(), event.key(), error);
                }
            });
        } catch (RuntimeException error) {
            log.error("Failed to send {} to {} with key {}", event.getClass().getSimpleName(),
                    event.topic(), event.key(), error);
        }
    }
}
