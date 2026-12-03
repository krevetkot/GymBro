package ru.itmo.gymbro.matching.adapter.out.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface MatchRepository extends JpaRepository<MatchEntity, Long> {

    public Optional<MatchEntity> findByUser1IdAndUser2Id(long user1Id, long user2Id);

    public Page<MatchEntity> findByUser1IdOrUser2Id(long user1Id, long user2Id, Pageable pageable);

    public void deleteByUser1IdOrUser2Id(long user1Id, long user2Id);

    @Query(value = "SELECT COUNT(*) FROM (SELECT pg_advisory_xact_lock(hashtextextended(:pairKey, 0))) AS locked",
            nativeQuery = true)
    public long acquirePairLock(String pairKey);

    default Optional<MatchEntity> findByPair(long oneUserId, long anotherUserId) {
        return findByUser1IdAndUser2Id(
                Math.min(oneUserId, anotherUserId),
                Math.max(oneUserId, anotherUserId));
    }

    default Page<MatchEntity> findInvolving(long userId, Pageable pageable) {
        return findByUser1IdOrUser2Id(userId, userId, pageable);
    }

    default void lockPairUntilCommit(long oneUserId, long anotherUserId) {
        acquirePairLock("match:" + Math.min(oneUserId, anotherUserId)
                + ":" + Math.max(oneUserId, anotherUserId));
    }
}
