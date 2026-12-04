package ru.itmo.gymbro.profile.adapter.out.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.itmo.gymbro.AbstractIntegrationTest;
import ru.itmo.gymbro.profile.domain.SportLevel;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class UserProfileRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private UserProfileRepository profiles;

    @Test
    @DisplayName("Анкета сохраняется вместе с видами спорта и залами")
    void savesWholeAggregate() {
        long userId = testUsers.active();
        long sportId = testCatalog.sport();
        long gymId = testCatalog.gym();

        UserProfileEntity profile = UserProfileEntity.create(userId, "Ксения", LocalDate.of(2003, 5, 17), "люблю бегать");
        profile.replaceSports(Set.of(UserSportEntity.of(sportId, SportLevel.BEGINNER)));
        profile.replaceGyms(Set.of(UserGymEntity.of(gymId)));

        UserProfileEntity saved = profiles.save(profile);
        assertThat(saved.getId()).isNotNull();

        UserProfileEntity reloaded = profiles.findByUserId(userId).orElseThrow();
        assertThat(reloaded.getName()).isEqualTo("Ксения");
        assertThat(reloaded.getBirthDate()).isEqualTo(LocalDate.of(2003, 5, 17));
        assertThat(reloaded.getAbout()).isEqualTo("люблю бегать");
        assertThat(reloaded.getSports()).extracting(UserSportEntity::getSportId).containsExactly(sportId);
        assertThat(reloaded.getSports().iterator().next().getLevel()).isEqualTo(SportLevel.BEGINNER);
        assertThat(reloaded.getGyms()).extracting(UserGymEntity::getGymId).containsExactly(gymId);
    }

    @Test
    @DisplayName("Замена видов спорта переписывает коллекцию целиком")
    void replacesSports() {
        long userId = testUsers.active();
        long running = testCatalog.sport();
        long swimming = testCatalog.sport();

        UserProfileEntity profile = UserProfileEntity.create(userId, "Анна", LocalDate.of(2000, 1, 1), null);
        profile.replaceSports(Set.of(UserSportEntity.of(running, SportLevel.ADVANCED)));
        profiles.save(profile);

        UserProfileEntity stored = profiles.findByUserId(userId).orElseThrow();
        stored.replaceSports(Set.of(UserSportEntity.of(swimming, SportLevel.BEGINNER)));
        profiles.save(stored);

        UserProfileEntity reloaded = profiles.findByUserId(userId).orElseThrow();
        assertThat(reloaded.getSports()).extracting(UserSportEntity::getSportId).containsExactly(swimming);
    }

    @Test
    @DisplayName("Анкета удаляется вместе с детьми")
    void deletesProfile() {
        long userId = testUsers.active();
        long sportId = testCatalog.sport();
        UserProfileEntity profile = UserProfileEntity.create(userId, "Вера", LocalDate.of(1998, 7, 7), null);
        profile.replaceSports(Set.of(UserSportEntity.of(sportId, SportLevel.INTERMEDIATE)));
        profiles.save(profile);

        profiles.deleteByUserId(userId);

        assertThat(profiles.existsByUserId(userId)).isFalse();
    }
}
