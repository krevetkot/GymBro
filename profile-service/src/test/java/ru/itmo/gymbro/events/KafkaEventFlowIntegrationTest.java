package ru.itmo.gymbro.events;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.utility.DockerImageName;
import ru.itmo.gymbro.AbstractIntegrationTest;
import ru.itmo.gymbro.profile.adapter.out.client.CatalogSnapshotCache;
import ru.itmo.gymbro.profile.adapter.out.client.UserStateCache;
import ru.itmo.gymbro.shared.api.NotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;

class KafkaEventFlowIntegrationTest extends AbstractIntegrationTest {
    private static final KafkaContainer KAFKA = new KafkaContainer(DockerImageName.parse("apache/kafka:4.1.0"));

    static {
        KAFKA.start();
        try (AdminClient admin = AdminClient.create(Map.of(
                AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers()))) {
            admin.createTopics(List.of(new NewTopic(Topics.USER_EVENTS, 1, (short) 1),
                    new NewTopic(Topics.CATALOG_EVENTS, 1, (short) 1))).all().get(15, TimeUnit.SECONDS);
        } catch (Exception error) {
            throw new IllegalStateException("Не удалось подготовить Kafka для теста", error);
        }
    }

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
    }

    @Autowired private KafkaTemplate<Object, Object> kafka;
    @Autowired private UserStateCache users;
    @Autowired private CatalogSnapshotCache catalog;

    @Test
    void kafkaEventsUpdateSnapshotsAndApplyDeletions() throws Exception {
        long userId = 900_001L;
        long sportId = 900_002L;
        kafka.send(Topics.USER_EVENTS, Long.toString(userId),
                new UserStateChanged(EventMetadata.of(1), userId, true, false, "TRAINER"))
                .get(10, TimeUnit.SECONDS);
        kafka.send(Topics.CATALOG_EVENTS, "SPORT:" + sportId,
                new CatalogItemChanged(EventMetadata.of(1), CatalogItemDeleted.Kind.SPORT,
                        sportId, "Бег", null, null)).get(10, TimeUnit.SECONDS);

        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            assertThat(users.trainerIds(Set.of(userId), ignored -> Set.of())).contains(userId);
            assertThat(catalog.sport(sportId).orElseThrow().name()).isEqualTo("Бег");
        });

        kafka.send(Topics.USER_EVENTS, Long.toString(userId),
                new UserDeleted(EventMetadata.of(2), userId)).get(10, TimeUnit.SECONDS);
        kafka.send(Topics.CATALOG_EVENTS, "SPORT:" + sportId,
                new CatalogItemDeleted(EventMetadata.of(2), CatalogItemDeleted.Kind.SPORT, sportId))
                .get(10, TimeUnit.SECONDS);

        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            assertThat(users.trainerIds(Set.of(userId), ignored -> Set.of())).doesNotContain(userId);
            assertThatThrownBy(() -> catalog.sport(sportId)).isInstanceOf(NotFoundException.class);
        });
    }
}
