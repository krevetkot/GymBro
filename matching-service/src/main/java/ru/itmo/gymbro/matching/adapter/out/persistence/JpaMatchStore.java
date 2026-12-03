package ru.itmo.gymbro.matching.adapter.out.persistence;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import ru.itmo.gymbro.matching.application.port.out.MatchStore;
import ru.itmo.gymbro.matching.domain.Match;

@Repository
@RequiredArgsConstructor
class JpaMatchStore implements MatchStore {
    private final MatchRepository repository;

    @Override
    public void lockPairUntilCommit(long oneUserId, long anotherUserId) {
        repository.lockPairUntilCommit(oneUserId, anotherUserId);
    }

    @Override
    public Optional<Match> findByPair(long oneUserId, long anotherUserId) {
        return repository.findByPair(oneUserId, anotherUserId).map(JpaMatchStore::toDomain);
    }

    @Override
    public Match save(Match match) {
        return toDomain(repository.save(new MatchEntity(
                match.id(), match.user1Id(), match.user2Id(), match.createdAt())));
    }

    @Override
    public Page<Match> findInvolving(long userId, Pageable pageable) {
        return repository.findInvolving(userId, pageable).map(JpaMatchStore::toDomain);
    }

    @Override public void deleteInvolving(long userId) {
        repository.deleteByUser1IdOrUser2Id(userId, userId);
    }

    private static Match toDomain(MatchEntity entity) {
        return new Match(entity.getId(), entity.getUser1Id(), entity.getUser2Id(), entity.getCreatedAt());
    }
}
