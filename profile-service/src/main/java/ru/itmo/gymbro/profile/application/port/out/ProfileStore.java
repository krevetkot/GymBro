package ru.itmo.gymbro.profile.application.port.out;

import java.util.Collection;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import ru.itmo.gymbro.profile.domain.UserProfile;

public interface ProfileStore {
    Optional<UserProfile> findByUserId(long userId);
    Optional<UserProfile> findByUserIdForUpdate(long userId);
    UserProfile save(UserProfile profile);
    Slice<UserProfile> findFeed(long viewerProfileId, Collection<Long> excludedUserIds, Pageable pageable);
    void deleteByUserId(long userId);
    void removeSportReferences(long sportId);
    void removeGymReferences(long gymId);
}
