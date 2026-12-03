package ru.itmo.gymbro.profile.domain;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class UserSport {

    private Long id;

    @EqualsAndHashCode.Include
    @ToString.Include
    private long sportId;

    @ToString.Include
    private SportLevel level;

    public UserSport(Long id, long sportId, SportLevel level) {
        if (sportId <= 0) {
            throw new IllegalArgumentException("Вид спорта обязателен");
        }
        if (level == null) {
            throw new IllegalArgumentException("Уровень обязателен");
        }
        this.id = id;
        this.sportId = sportId;
        this.level = level;
    }

    public static UserSport of(long sportId, SportLevel level) {
        return new UserSport(null, sportId, level);
    }

    void changeLevel(SportLevel newLevel) {
        this.level = newLevel;
    }
}
