package ru.itmo.gymbro.profile.adapter.out.persistence;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.gymbro.profile.application.port.out.ProfileStore;
import ru.itmo.gymbro.profile.domain.UserProfile;
import ru.itmo.gymbro.profile.repository.UserProfileRepository;

@Repository
@RequiredArgsConstructor
class JpaProfileStore implements ProfileStore {
    private final UserProfileRepository repository;

    @Override
    public Optional<UserProfile> findByUserId(long userId) {
        return repository.findByUserId(userId).map(JpaProfileStore::toDomain);
    }

    @Override
    public Optional<UserProfile> findByUserIdForUpdate(long userId) {
        return repository.findByUserIdForUpdate(userId).map(JpaProfileStore::toDomain);
    }

    @Override
    public UserProfile save(UserProfile profile) {
        ru.itmo.gymbro.profile.model.UserProfile entity;
        if (profile.getId() == null) {
            entity = new ru.itmo.gymbro.profile.model.UserProfile(null, profile.getUserId(),
                    profile.getName(), profile.getBirthDate(), profile.getAbout(),
                    sportsToEntities(profile), gymsToEntities(profile), profile.getUpdatedAt());
        } else {
            entity = repository.findById(profile.getId()).orElseThrow();
            entity.edit(profile.getName(), profile.getBirthDate(), profile.getAbout());
            entity.replaceSports(sportsToEntities(profile));
            entity.replaceGyms(gymsToEntities(profile));
        }
        if (profile.getHourlyRate() != null || entity.getHourlyRate() != null) {
            entity.changeHourlyRate(profile.getHourlyRate());
        }
        return toDomain(repository.save(entity));
    }

    @Override
    public Slice<UserProfile> findFeed(long viewerProfileId, Collection<Long> excludedUserIds, Pageable pageable) {
        return repository.findFeed(viewerProfileId, excludedUserIds, pageable).map(JpaProfileStore::toDomain);
    }

    @Override
    @Transactional
    public void deleteByUserId(long userId) {
        repository.findByUserId(userId).ifPresent(repository::delete);
    }

    @Override public void removeSportReferences(long sportId) { repository.removeSportReferences(sportId); }
    @Override public void removeGymReferences(long gymId) { repository.removeGymReferences(gymId); }

    private static UserProfile toDomain(ru.itmo.gymbro.profile.model.UserProfile entity) {
        Set<ru.itmo.gymbro.profile.domain.UserSport> sports = entity.getSports().stream()
                .map(sport -> new ru.itmo.gymbro.profile.domain.UserSport(sport.getId(), sport.getSportId(),
                        ru.itmo.gymbro.profile.domain.SportLevel.valueOf(sport.getLevel().name())))
                .collect(Collectors.toSet());
        Set<ru.itmo.gymbro.profile.domain.UserGym> gyms = entity.getGyms().stream()
                .map(gym -> new ru.itmo.gymbro.profile.domain.UserGym(gym.getId(), gym.getGymId()))
                .collect(Collectors.toSet());
        return new UserProfile(entity.getId(), entity.getUserId(), entity.getName(), entity.getBirthDate(),
                entity.getAbout(), sports, gyms, entity.getUpdatedAt(), entity.getHourlyRate());
    }

    private static Set<ru.itmo.gymbro.profile.model.UserSport> sportsToEntities(UserProfile profile) {
        return profile.getSports().stream()
                .map(sport -> new ru.itmo.gymbro.profile.model.UserSport(sport.getId(), sport.getSportId(),
                        ru.itmo.gymbro.profile.model.SportLevel.valueOf(sport.getLevel().name())))
                .collect(Collectors.toSet());
    }

    private static Set<ru.itmo.gymbro.profile.model.UserGym> gymsToEntities(UserProfile profile) {
        return profile.getGyms().stream()
                .map(gym -> new ru.itmo.gymbro.profile.model.UserGym(gym.getId(), gym.getGymId()))
                .collect(Collectors.toSet());
    }
}
