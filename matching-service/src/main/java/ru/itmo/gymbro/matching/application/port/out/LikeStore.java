package ru.itmo.gymbro.matching.application.port.out;

import java.util.List;
import ru.itmo.gymbro.matching.domain.Like;

public interface LikeStore {
    List<Long> findLikedUserIds(long userId);
    boolean existsBetween(long fromUserId, long toUserId);
    Like save(Like like);
    void deleteInvolving(long userId);
}
