package ru.itmo.gymbro.events;

import org.apache.kafka.common.header.internals.RecordHeaders;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.support.serializer.JacksonJsonDeserializer;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

import static org.assertj.core.api.Assertions.assertThat;

class KafkaEventContractTest {
    @Test
    void polymorphicUserAndCatalogEventsRetainTheirTypes() {
        UserStateChanged user = new UserStateChanged(EventMetadata.of(1), 7, true, false, "TRAINER");
        CatalogItemChanged catalog = new CatalogItemChanged(EventMetadata.of(1),
                CatalogItemDeleted.Kind.GYM, 9, "Зал", "Москва", "Ленина, 1");

        assertThat(roundTrip(user)).isEqualTo(user);
        assertThat(roundTrip(catalog)).isEqualTo(catalog);
    }

    private static IntegrationEvent roundTrip(IntegrationEvent event) {
        var headers = new RecordHeaders();
        var serializer = new JacksonJsonSerializer<IntegrationEvent>();
        byte[] bytes = serializer.serialize(event.topic(), headers, event);
        var deserializer = new JacksonJsonDeserializer<IntegrationEvent>(IntegrationEvent.class);
        deserializer.addTrustedPackages("ru.itmo.gymbro.events");
        return deserializer.deserialize(event.topic(), headers, bytes);
    }
}
