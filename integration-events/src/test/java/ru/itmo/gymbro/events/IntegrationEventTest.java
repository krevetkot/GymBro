package ru.itmo.gymbro.events;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.time.Instant;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class IntegrationEventTest {
    private static final EventMetadata METADATA = EventMetadata.of(1);
    private static final UUID FILE_ID = UUID.randomUUID();

    @ParameterizedTest
    @MethodSource("events")
    void eventKnowsItsTopicAndKey(IntegrationEvent event, String topic, String key) {
        assertThat(event.topic()).isEqualTo(topic);
        assertThat(event.key()).isEqualTo(key);
        assertThat(event.metadata()).isEqualTo(METADATA);
    }

    private static Stream<Arguments> events() {
        return Stream.of(
                arguments(new UserStateChanged(METADATA, 1, true, false, "USER"), "user-events", "1"),
                arguments(new UserDeleted(METADATA, 2), "user-events", "2"),
                arguments(new CatalogItemChanged(METADATA, CatalogItemDeleted.Kind.GYM, 3, "Зал", "Город", "Адрес"),
                        "catalog-events", "GYM:3"),
                arguments(new CatalogItemDeleted(METADATA, CatalogItemDeleted.Kind.SPORT, 4),
                        "catalog-events", "SPORT:4"),
                arguments(new CertificateReviewed(METADATA, 5, 50, true), "certificate-events", "5"),
                arguments(new MatchCreated(METADATA, 6, 60, 61), "match-events", "6"),
                arguments(new GymRequestReviewed(METADATA, 7, 70, false), "gym-request-events", "7"),
                arguments(new FileUploaded(METADATA, FILE_ID, 8, "CERTIFICATE"), "file-events", FILE_ID.toString()),
                arguments(new FileDeleted(METADATA, FILE_ID, 8), "file-events", FILE_ID.toString()));
    }

    @Test
    void everyEventGetsItsOwnId() {
        assertThat(EventMetadata.of(1).eventId()).isNotEqualTo(EventMetadata.of(1).eventId());
    }

    @Test
    void metadataRequiresIdAndTime() {
        assertThatNullPointerException().isThrownBy(() -> new EventMetadata(null, Instant.now(), 1));
        assertThatNullPointerException().isThrownBy(() -> new EventMetadata(UUID.randomUUID(), null, 1));
    }
}
