package ru.itmo.gymbro.events;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionSynchronizationUtils;

@ExtendWith(OutputCaptureExtension.class)
class KafkaEventPublisherTest {
    @SuppressWarnings("unchecked")
    private final KafkaTemplate<Object, Object> kafka = mock(KafkaTemplate.class);
    private final KafkaEventPublisher publisher = new KafkaEventPublisher(kafka);
    private final UserDeleted event = new UserDeleted(EventMetadata.of(1), 42);

    @BeforeEach
    void kafkaAcceptsMessages() {
        when(kafka.send(any(String.class), any(), any())).thenReturn(CompletableFuture.completedFuture(null));
        clearInvocations(kafka);
    }

    @AfterEach
    void closeTransaction() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void sendsImmediatelyWithoutTransaction(CapturedOutput output) {
        publisher.publish(event);

        verify(kafka).send("user-events", "42", event);
        assertThat(output).doesNotContain("Failed to");
    }

    @Test
    void waitsForCommitInsideTransaction() {
        TransactionSynchronizationManager.initSynchronization();

        publisher.publish(event);
        verifyNoInteractions(kafka);

        TransactionSynchronizationUtils.triggerAfterCommit();
        verify(kafka).send("user-events", "42", event);
    }

    @Test
    void sendsNothingAfterRollback() {
        TransactionSynchronizationManager.initSynchronization();

        publisher.publish(event);
        TransactionSynchronizationManager.getSynchronizations()
                .forEach(it -> it.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));

        verifyNoInteractions(kafka);
    }

    @Test
    void logsDeliveryFailure(CapturedOutput output) {
        when(kafka.send("user-events", "42", event))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("broker is down")));

        publisher.publish(event);

        assertThat(output).contains("Failed to publish UserDeleted to user-events with key 42");
    }

    @Test
    void logsSendFailureInsteadOfBreakingTheCaller(CapturedOutput output) {
        when(kafka.send("user-events", "42", event)).thenThrow(new IllegalStateException("no metadata"));

        publisher.publish(event);

        assertThat(output).contains("Failed to send UserDeleted to user-events with key 42");
    }
}
