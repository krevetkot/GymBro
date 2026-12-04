package ru.itmo.gymbro.catalog.adapter.out.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.itmo.gymbro.catalog.domain.RequestStatus;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CatalogEntityTest {

    @Test
    @DisplayName("Виды спорта равны по названию без учёта пробелов по краям")
    void sportsAreEqualByName() {
        SportEntity sport = new SportEntity(1L, " Бег ");
        SportEntity same = SportEntity.of("Бег");

        assertThat(sport).isEqualTo(same).hasSameHashCodeAs(same).isNotEqualTo(SportEntity.of("Йога"));
        assertThat(sport).isEqualTo(sport).isNotEqualTo(null).isNotEqualTo("Бег");
        assertThat(sport.toString()).contains("id=1", "name=Бег");
        assertThatThrownBy(() -> SportEntity.of(" ")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Залы равны по городу и адресу, название не важно")
    void gymsAreEqualByCityAndAddress() {
        GymEntity gym = new GymEntity(1L, "Атлант", "Москва", "Ленина, 1");
        GymEntity sameAddress = GymEntity.of("Другой", " Москва ", " Ленина, 1 ");

        assertThat(gym).isEqualTo(sameAddress).hasSameHashCodeAs(sameAddress)
                .isNotEqualTo(GymEntity.of("Атлант", "Москва", "Ленина, 2"));
        assertThat(gym).isEqualTo(gym).isNotEqualTo(null).isNotEqualTo("Атлант");
        assertThat(gym.toString()).contains("name=Атлант", "city=Москва", "address=Ленина, 1");
    }

    @Test
    @DisplayName("Зал можно переименовать и перенести, пустые значения запрещены")
    void gymChangesKeepInvariants() {
        GymEntity gym = GymEntity.of("Атлант", "Москва", "Ленина, 1");

        gym.rename(" Атлант 2 ");
        gym.relocate(" Казань ", " Баумана, 5 ");

        assertThat(gym.getName()).isEqualTo("Атлант 2");
        assertThat(gym.getCity()).isEqualTo("Казань");
        assertThat(gym.getAddress()).isEqualTo("Баумана, 5");
        assertThatThrownBy(() -> gym.rename(" ")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> gym.relocate("Казань", null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Заявки равны только по id; новые заявки без id равны лишь самим себе")
    void requestsAreEqualById() {
        GymRequestEntity stored = new GymRequestEntity(5L, 7, "Атлант", "Москва", "Ленина, 1",
                RequestStatus.PENDING, null, null, null);
        GymRequestEntity sameId = new GymRequestEntity(5L, 8, "Другой", "Казань", "Баумана, 5",
                RequestStatus.PENDING, null, null, null);
        GymRequestEntity fresh = GymRequestEntity.submit(7, "Атлант", "Москва", "Ленина, 1");

        assertThat(stored).isEqualTo(sameId).hasSameHashCodeAs(sameId);
        assertThat(fresh).isEqualTo(fresh).isNotEqualTo(GymRequestEntity.submit(7, "Атлант", "Москва", "Ленина, 1"));
        assertThat(stored).isNotEqualTo(null).isNotEqualTo("заявка");
        assertThat(stored.toString()).contains("id=5", "author=7", "status=PENDING");
        assertThat(stored.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Заявка рассматривается один раз; одобренная ссылается на зал, отклонённая — нет")
    void requestReviewRules() {
        GymRequestEntity approved = GymRequestEntity.submit(7, "Атлант", "Москва", "Ленина, 1");
        approved.approve(10, 20);
        GymRequestEntity rejected = GymRequestEntity.submit(7, "Атлант", "Москва", "Ленина, 2");
        rejected.reject(10);

        assertThat(approved.getStatus()).isEqualTo(RequestStatus.APPROVED);
        assertThat(approved.getGymId()).isEqualTo(20);
        assertThat(rejected.getStatus()).isEqualTo(RequestStatus.REJECTED);
        assertThat(rejected.getGymId()).isNull();
        assertThatThrownBy(() -> approved.reject(10)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new GymRequestEntity(null, 7, "Атлант", "Москва", "Ленина, 1",
                RequestStatus.APPROVED, 10L, null, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new GymRequestEntity(null, 0, "Атлант", "Москва", "Ленина, 1",
                RequestStatus.PENDING, null, null, null)).isInstanceOf(IllegalArgumentException.class);
    }
}
