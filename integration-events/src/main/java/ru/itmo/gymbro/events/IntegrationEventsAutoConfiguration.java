package ru.itmo.gymbro.events;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Обработка ошибок потребителей: три повтора с паузой в секунду, затем сообщение уходит
 * в {@code <topic>.DLT} в ту же партицию. Сообщения, которые не удалось десериализовать,
 * отправляются в DLT сразу.
 */
@AutoConfiguration(after = KafkaAutoConfiguration.class)
public class IntegrationEventsAutoConfiguration {

    private static final long RETRY_INTERVAL_MS = 1000L;
    private static final long MAX_RETRIES = 3L;

    @Bean
    @ConditionalOnMissingBean(EventPublisher.class)
    @ConditionalOnProperty(name = "gymbro.events.enabled", havingValue = "true", matchIfMissing = true)
    EventPublisher eventPublisher(KafkaTemplate<Object, Object> kafka) {
        return new KafkaEventPublisher(kafka);
    }

    @Bean
    @ConditionalOnMissingBean(EventPublisher.class)
    @ConditionalOnProperty(name = "gymbro.events.enabled", havingValue = "false")
    EventPublisher disabledEventPublisher() {
        return event -> { };
    }

    @Bean
    @ConditionalOnMissingBean(CommonErrorHandler.class)
    DefaultErrorHandler integrationEventsErrorHandler(KafkaOperations<?, ?> kafka) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(kafka);
        return new DefaultErrorHandler(recoverer, new FixedBackOff(RETRY_INTERVAL_MS, MAX_RETRIES));
    }
}
