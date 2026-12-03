package ru.itmo.gymbro.matching.adapter.out.persistence;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import ru.itmo.gymbro.matching.application.port.out.LikeStore;
import ru.itmo.gymbro.matching.domain.Like;

@Repository
@RequiredArgsConstructor
class JpaLikeStore implements LikeStore {
    private final LikeRepository repository;

    @Override
    public List<Long> findLikedUserIds(long userId) {
        return repository.findLikedUserIds(userId);
    }

    @Override
    public boolean existsBetween(long fromUserId, long toUserId) {
        return repository.existsBetween(fromUserId, toUserId);
    }

    @Override
    public Like save(Like like) {
        LikeEntity saved = repository.save(
                new LikeEntity(like.id(), like.fromUserId(),
                        like.toUserId(), like.createdAt()));
        return new Like(saved.getId(), saved.getFromUserId(), saved.getToUserId(), saved.getCreatedAt());
    }

    @Override public void deleteInvolving(long userId) {
        repository.deleteByFromUserIdOrToUserId(userId, userId);
    }
}
