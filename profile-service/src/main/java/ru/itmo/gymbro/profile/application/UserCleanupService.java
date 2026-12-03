package ru.itmo.gymbro.profile.application;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.itmo.gymbro.profile.application.port.out.ProfileStore;

@Service
@RequiredArgsConstructor
public class UserCleanupService {
    private final ProfileStore profiles;

    public void deleteProfile(long userId) { profiles.deleteByUserId(userId); }

    public void removeSport(long sportId) { profiles.removeSportReferences(sportId); }
    public void removeGym(long gymId) { profiles.removeGymReferences(gymId); }
}
