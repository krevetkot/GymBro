package ru.itmo.gymbro.events;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.kafka.listener.DefaultErrorHandler;

class IntegrationEventsAutoConfigurationTest {
    private final ApplicationContextRunner context = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(KafkaAutoConfiguration.class,
                    IntegrationEventsAutoConfiguration.class));

    @Test
    void publishesToKafkaByDefault() {
        context.run(it -> {
            assertThat(it).getBean(EventPublisher.class).isInstanceOf(KafkaEventPublisher.class);
            assertThat(it).hasSingleBean(DefaultErrorHandler.class);
        });
    }

    @Test
    void publishingCanBeDisabled() {
        context.withPropertyValues("gymbro.events.enabled=false").run(it -> {
            assertThat(it).hasSingleBean(EventPublisher.class).doesNotHaveBean(KafkaEventPublisher.class);
            it.getBean(EventPublisher.class).publish(new UserDeleted(EventMetadata.of(1), 1));
        });
    }
}
