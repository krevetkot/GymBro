package ru.itmo.gymbro.matching.application;

import org.junit.jupiter.api.Test;
import ru.itmo.gymbro.matching.application.port.out.LikeStore;
import ru.itmo.gymbro.matching.application.port.out.MatchStore;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;

class UserCleanupServiceTest {
    @Test
    void removesMatchesAndLikesForDeletedUser() {
        LikeStore likes = mock(LikeStore.class);
        MatchStore matches = mock(MatchStore.class);

        new UserCleanupService(likes, matches).deleteInvolving(7);

        var order = inOrder(matches, likes);
        order.verify(matches).deleteInvolving(7);
        order.verify(likes).deleteInvolving(7);
    }
}
