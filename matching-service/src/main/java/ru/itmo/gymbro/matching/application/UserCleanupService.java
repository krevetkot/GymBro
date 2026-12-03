package ru.itmo.gymbro.matching.application;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.gymbro.matching.application.port.out.LikeStore;
import ru.itmo.gymbro.matching.application.port.out.MatchStore;

@Service
@RequiredArgsConstructor
public class UserCleanupService {
    private final LikeStore likes;
    private final MatchStore matches;

    @Transactional
    public void deleteInvolving(long userId) {
        matches.deleteInvolving(userId);
        likes.deleteInvolving(userId);
    }
}
