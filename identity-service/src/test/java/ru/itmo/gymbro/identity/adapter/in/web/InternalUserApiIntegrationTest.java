package ru.itmo.gymbro.identity.adapter.in.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.itmo.gymbro.AbstractIntegrationTest;
import ru.itmo.gymbro.identity.adapter.out.persistence.UserEntity;
import ru.itmo.gymbro.identity.adapter.out.persistence.UserRepository;
import ru.itmo.gymbro.identity.domain.Role;

import java.util.UUID;

class InternalUserApiIntegrationTest extends AbstractIntegrationTest {

    private static final String INTERNAL_USERS = "/internal/v1/users";

    @Autowired
    private UserRepository users;

    private String marker;

    @BeforeEach
    void setUp() {
        marker = UUID.randomUUID().toString().substring(0, 8);
    }

    @Test
    @DisplayName("Снапшот пользователя содержит только id, активность, признак админа и роль")
    void returnsSnapshot() {
        long id = users.save(UserEntity.register(marker + "@mail.ru", "hash")).getId();

        client.get().uri(INTERNAL_USERS + "/" + id).exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(id)
                .jsonPath("$.active").isEqualTo(true)
                .jsonPath("$.admin").isEqualTo(false)
                .jsonPath("$.role").isEqualTo("USER")
                .jsonPath("$.email").doesNotExist()
                .jsonPath("$.password").doesNotExist();
    }

    @Test
    @DisplayName("Снапшот несуществующего пользователя — 404")
    void missingUser() {
        client.get().uri(INTERNAL_USERS + "/" + Long.MAX_VALUE).exchange().expectStatus().isNotFound();
    }

    @Test
    @DisplayName("Снапшот удалённого пользователя — 404, как будто его нет")
    void deletedUserIsMissing() {
        UserEntity user = users.save(UserEntity.register(marker + "-deleted@mail.ru", "hash"));
        user.delete();
        users.save(user);

        client.get().uri(INTERNAL_USERS + "/" + user.getId()).exchange().expectStatus().isNotFound();
    }

    @Test
    @DisplayName("Из переданных id возвращаются только активные: без забаненных, удалённых и несуществующих")
    void filtersActiveIds() {
        UserEntity bannedUser = UserEntity.register(marker + "-banned@mail.ru", "hash");
        bannedUser.ban();
        long banned = users.save(bannedUser).getId();
        UserEntity deletedUser = UserEntity.register(marker + "-gone@mail.ru", "hash");
        deletedUser.delete();
        long deleted = users.save(deletedUser).getId();
        long active = users.save(UserEntity.register(marker + "-active@mail.ru", "hash")).getId();

        client.get().uri(INTERNAL_USERS + "/active-ids?ids={a},{b},{c},{d}", active, banned, deleted, Long.MAX_VALUE)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0]").isEqualTo(active);
        client.get().uri(INTERNAL_USERS + "/active-ids").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.length()").isEqualTo(0);
    }

    @Test
    @DisplayName("Больше 50 id за запрос — 400")
    void limitsActiveIdsRequest() {
        String ids = java.util.stream.LongStream.rangeClosed(1, 51)
                .mapToObj(Long::toString).collect(java.util.stream.Collectors.joining(","));

        client.get().uri(INTERNAL_USERS + "/active-ids?ids=" + ids).exchange().expectStatus().isBadRequest();
    }

    @Test
    @DisplayName("Из переданных пользователей возвращаются только тренеры, удалённые — нет")
    void listsTrainerIds() {
        UserEntity trainerUser = UserEntity.register(marker + "-coach@mail.ru", "hash");
        trainerUser.changeRole(Role.TRAINER);
        long trainer = users.save(trainerUser).getId();
        UserEntity goneTrainerUser = UserEntity.register(marker + "-gone-coach@mail.ru", "hash");
        goneTrainerUser.changeRole(Role.TRAINER);
        goneTrainerUser.delete();
        long goneTrainer = users.save(goneTrainerUser).getId();
        long plain = users.save(UserEntity.register(marker + "-plain@mail.ru", "hash")).getId();

        client.get().uri(INTERNAL_USERS + "/trainer-ids?ids=" + trainer + "," + goneTrainer + "," + plain).exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0]").isEqualTo(trainer);
        client.get().uri(INTERNAL_USERS + "/trainer-ids").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.length()").isEqualTo(0);
    }
}
