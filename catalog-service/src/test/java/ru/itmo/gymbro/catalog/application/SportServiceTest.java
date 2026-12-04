package ru.itmo.gymbro.catalog.application;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import ru.itmo.gymbro.catalog.application.port.out.SportStore;
import ru.itmo.gymbro.catalog.domain.Sport;
import ru.itmo.gymbro.events.CatalogItemChanged;
import ru.itmo.gymbro.events.CatalogItemDeleted;
import ru.itmo.gymbro.events.EventPublisher;
import ru.itmo.gymbro.shared.api.ConflictException;
import ru.itmo.gymbro.shared.api.CurrentUserAccess;
import ru.itmo.gymbro.shared.api.ForbiddenException;
import ru.itmo.gymbro.shared.api.NotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class SportServiceTest {

    private final SportStore sports = mock(SportStore.class);
    private final CurrentUserAccess access = mock(CurrentUserAccess.class);
    private final EventPublisher events = mock(EventPublisher.class);
    private final SportService service = new SportService(sports, access, events);

    @BeforeEach
    void actAsAdmin() {
        when(access.requireAdmin()).thenReturn(Mono.just(10L));
    }

    @Test
    void deniedChangesNeverAccessTheRepository() {
        when(access.requireAdmin()).thenReturn(Mono.error(new ForbiddenException("Требуется администратор")));

        StepVerifier.create(service.create("Sport")).verifyError(ForbiddenException.class);
        StepVerifier.create(service.delete(1L)).verifyError(ForbiddenException.class);
        verifyNoInteractions(sports);
    }

    @Test
    void trimsFieldsBeforeDuplicateCheckAndSave() {
        when(sports.existsByName("Sport")).thenReturn(Mono.just(false));
        when(sports.save(any(Sport.class))).thenAnswer(invocation -> {
            Sport candidate = invocation.getArgument(0);
            return Mono.just(new Sport(1L, candidate.getName()));
        });

        StepVerifier.create(service.create(" Sport "))
                .assertNext(created -> assertThat(created.getName()).isEqualTo("Sport"))
                .verifyComplete();
        verify(events).publish(any(CatalogItemChanged.class));
    }

    @Test
    void doesNotSaveDuplicate() {
        when(sports.existsByName("Sport")).thenReturn(Mono.just(true));

        StepVerifier.create(service.create(" Sport ")).verifyError(ConflictException.class);
        verify(sports, never()).save(any());
    }

    @Test
    void invalidNameFailsWithoutTouchingRepository() {
        StepVerifier.create(service.create("  ")).verifyError(IllegalArgumentException.class);
        verify(sports, never()).existsByName(any());
    }

    @Test
    void missingDeleteDoesNotWriteAnything() {
        when(sports.findById(1L)).thenReturn(Mono.empty());

        StepVerifier.create(service.delete(1L)).verifyError(NotFoundException.class);
        verify(sports, never()).delete(any(Sport.class));
    }

    @Test
    void successfulDeletePublishesCatalogEvent() {
        when(sports.findById(1L)).thenReturn(Mono.just(new Sport(1L, "Running")));
        when(sports.delete(any(Sport.class))).thenReturn(Mono.empty());

        StepVerifier.create(service.delete(1L)).verifyComplete();

        verify(events).publish(any(CatalogItemDeleted.class));
    }
}
