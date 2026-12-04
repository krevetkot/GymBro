package ru.itmo.gymbro.identity.adapter.out.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.itmo.gymbro.AbstractIntegrationTest;
import ru.itmo.gymbro.identity.domain.Role;
import ru.itmo.gymbro.identity.domain.UserStatus;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class UserRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private UserRepository users;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("Пользователь сохраняется и читается обратно")
    void savesAndReadsUser() {
        UserEntity saved = users.save(UserEntity.register("Ksenia@Mail.RU", "hash"));

        assertThat(saved.getId()).isNotNull();

        UserEntity found = users.findById(saved.getId()).orElseThrow();
        assertThat(found.getEmail()).isEqualTo("ksenia@mail.ru");
        assertThat(found.getPassword()).isEqualTo("hash");
        assertThat(found.getRole()).isEqualTo(Role.USER);
        assertThat(found.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(found.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Поиск по email не зависит от регистра")
    void findsByEmailIgnoringCase() {
        users.save(UserEntity.register("anna@mail.ru", "hash"));

        assertThat(users.findByEmail("ANNA@mail.ru")).isPresent();
        assertThat(users.existsByEmail("Anna@Mail.Ru")).isTrue();
        assertThat(users.existsByEmail("nobody@mail.ru")).isFalse();
    }

    @Test
    @DisplayName("Роль и статус переживают сохранение")
    void storesRoleAndStatus() {
        UserEntity user = users.save(UserEntity.register("trainer@mail.ru", "hash"));
        user.changeRole(Role.TRAINER);
        user.ban();
        users.save(user);

        UserEntity reloaded = users.findById(user.getId()).orElseThrow();
        assertThat(reloaded.getRole()).isEqualTo(Role.TRAINER);
        assertThat(reloaded.getStatus()).isEqualTo(UserStatus.BANNED);
        assertThat(reloaded.isActive()).isFalse();
    }

    @Test
    @DisplayName("Список пользователей отдаётся постранично")
    void listsUsersByPages() {
        for (int index = 0; index < 5; index++) {
            users.save(UserEntity.register("user" + index + "@mail.ru", "hash"));
        }

        Page<UserEntity> firstPage = users.findAll(PageRequest.of(0, 2));

        assertThat(firstPage.getContent()).hasSize(2);
        assertThat(firstPage.getTotalElements()).isGreaterThanOrEqualTo(5);
    }

    @Test
    @DisplayName("Удаление мягкое: строка остаётся, но пользователь пропадает из поиска и из активных")
    void softDeletesUser() {
        UserEntity user = users.save(UserEntity.register("temp@mail.ru", "hash"));

        user.delete();
        users.save(user);

        assertThat(users.findById(user.getId())).isPresent();
        assertThat(users.findByIdAndDeletedFalse(user.getId())).isEmpty();
        assertThat(users.findAllByDeletedFalse(PageRequest.of(0, 50)).getContent()).doesNotContain(user);
        assertThat(users.findActiveIds(List.of(user.getId()))).isEmpty();
        assertThat(user.isActive()).isFalse();
    }

    @Test
    @DisplayName("Из переданных id активными считаются только существующие, не удалённые и не заблокированные")
    void findsActiveIdsAmongGiven() {
        long active = users.save(UserEntity.register("active@mail.ru", "hash")).getId();
        UserEntity bannedUser = UserEntity.register("banned@mail.ru", "hash");
        bannedUser.ban();
        long banned = users.save(bannedUser).getId();
        UserEntity deletedUser = UserEntity.register("deleted@mail.ru", "hash");
        deletedUser.delete();
        long deleted = users.save(deletedUser).getId();
        long otherActive = users.save(UserEntity.register("other@mail.ru", "hash")).getId();

        assertThat(users.findActiveIds(List.of(active, banned, deleted, Long.MAX_VALUE)))
                .containsExactly(active);
        assertThat(users.findActiveIds(List.of(banned, deleted))).isEmpty();
        assertThat(users.findActiveIds(List.of(active))).doesNotContain(otherActive);
    }

    @Test
        @DisplayName("Миграция хранит пароль тестового администратора только как BCrypt-хэш")
    void seedsTestAdmin() {
        UserEntity admin = users.findByEmail("admin@gymbro.local").orElseThrow();

        assertThat(admin.getRole()).isEqualTo(Role.ADMIN);
        assertThat(admin.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(admin.getPassword()).isNotEqualTo("admin12345");
        assertThat(passwordEncoder.matches("admin12345", admin.getPassword())).isTrue();
    }
}
