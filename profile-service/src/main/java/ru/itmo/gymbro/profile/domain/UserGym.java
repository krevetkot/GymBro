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
public class UserGym {

    private Long id;

    @EqualsAndHashCode.Include
    @ToString.Include
    private long gymId;

    public UserGym(Long id, long gymId) {
        if (gymId <= 0) {
            throw new IllegalArgumentException("Зал обязателен");
        }
        this.id = id;
        this.gymId = gymId;
    }

    public static UserGym of(long gymId) {
        return new UserGym(null, gymId);
    }
}
