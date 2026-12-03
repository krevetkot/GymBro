package ru.itmo.gymbro.matching.application.port.out;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.itmo.gymbro.matching.domain.Match;

public interface MatchStore {
    void lockPairUntilCommit(long oneUserId, long anotherUserId);
    Optional<Match> findByPair(long oneUserId, long anotherUserId);
    Match save(Match match);
    Page<Match> findInvolving(long userId, Pageable pageable);
    void deleteInvolving(long userId);
}
