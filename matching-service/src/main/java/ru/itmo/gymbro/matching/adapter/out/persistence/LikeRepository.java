package ru.itmo.gymbro.matching.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LikeRepository extends JpaRepository<LikeEntity, Long> {

    public boolean existsByFromUserIdAndToUserId(long fromUserId, long toUserId);

    default boolean existsBetween(long fromUserId, long toUserId) {
        return existsByFromUserIdAndToUserId(fromUserId, toUserId);
    }

    @Query(value = "SELECT to_user_id FROM likes WHERE from_user_id = :fromUserId", nativeQuery = true)
    public List<Long> findLikedUserIds(long fromUserId);

    public void deleteByFromUserIdOrToUserId(long fromUserId, long toUserId);
}
