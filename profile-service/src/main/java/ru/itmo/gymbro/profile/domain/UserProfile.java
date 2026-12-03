package ru.itmo.gymbro.profile.domain;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class UserProfile {

    public static final int MAX_HOURLY_RATE = 100_000;

    @ToString.Include
    private Long id;

    @EqualsAndHashCode.Include
    @ToString.Include
    private long userId;

    @ToString.Include
    private String name;

    private LocalDate birthDate;

    private String about;

    private Set<UserSport> sports;

    private Set<UserGym> gyms;

    private Integer hourlyRate;

    private Instant updatedAt;

    public UserProfile(Long id, long userId, String name, LocalDate birthDate, String about,
                       Set<UserSport> sports, Set<UserGym> gyms, Instant updatedAt) {
        if (userId <= 0) {
            throw new IllegalArgumentException("Профиль должен быть привязан к пользователю");
        }
        this.id = id;
        this.userId = userId;
        this.name = checkName(name);
        this.birthDate = checkBirthDate(birthDate);
        this.about = normalizeAbout(about);
        this.sports = new LinkedHashSet<>(sports == null ? Set.of() : sports);
        this.gyms = new LinkedHashSet<>(gyms == null ? Set.of() : gyms);
        this.updatedAt = updatedAt == null ? Instant.now() : updatedAt;
    }

    public UserProfile(Long id, long userId, String name, LocalDate birthDate, String about,
                       Set<UserSport> sports, Set<UserGym> gyms, Instant updatedAt, Integer hourlyRate) {
        this(id, userId, name, birthDate, about, sports, gyms, updatedAt);
        this.hourlyRate = hourlyRate;
    }

    public static UserProfile create(long userId, String name, LocalDate birthDate, String about) {
        return new UserProfile(null, userId, name, birthDate, about, Set.of(), Set.of(), Instant.now());
    }

    public void edit(String newName, LocalDate newBirthDate, String newAbout) {
        this.name = checkName(newName);
        this.birthDate = checkBirthDate(newBirthDate);
        this.about = normalizeAbout(newAbout);
        touch();
    }

    public void replaceSports(Collection<UserSport> newSports) {
        Collection<UserSport> wanted = newSports == null ? Set.of() : newSports;
        sports.removeIf(sport -> !wanted.contains(sport));
        for (UserSport sport : wanted) {
            sports.stream()
                    .filter(sport::equals)
                    .findFirst()
                    .ifPresentOrElse(existing -> existing.changeLevel(sport.getLevel()), () -> sports.add(sport));
        }
        touch();
    }

    public void replaceGyms(Collection<UserGym> newGyms) {
        Collection<UserGym> wanted = newGyms == null ? Set.of() : newGyms;
        gyms.removeIf(gym -> !wanted.contains(gym));
        gyms.addAll(wanted);
        touch();
    }

    public int getAge() {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    public Set<UserSport> getSports() {
        return Collections.unmodifiableSet(sports);
    }

    public Set<UserGym> getGyms() {
        return Collections.unmodifiableSet(gyms);
    }

    public void changeHourlyRate(Integer newHourlyRate) {
        if (newHourlyRate != null && (newHourlyRate <= 0 || newHourlyRate > MAX_HOURLY_RATE)) {
            throw new IllegalArgumentException("Цена часа должна быть от 1 до " + MAX_HOURLY_RATE + " рублей");
        }
        this.hourlyRate = newHourlyRate;
        touch();
    }

    private void touch() {
        this.updatedAt = Instant.now();
    }

    private static String checkName(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Имя обязательно");
        }
        return value.trim();
    }

    private static LocalDate checkBirthDate(LocalDate value) {
        if (value == null) {
            throw new IllegalArgumentException("Дата рождения обязательна");
        }
        if (!value.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Дата рождения должна быть в прошлом");
        }
        return value;
    }

    private static String normalizeAbout(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
