package ru.itmo.gymbro.profile.adapter.out.persistence;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "user_profiles")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
public class UserProfileEntity {

    public static final int MAX_HOURLY_RATE = 100_000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    private Long id;

    @Positive
    @EqualsAndHashCode.Include
    @ToString.Include
    private long userId;

    @NotBlank
    @Size(max = 100)
    @ToString.Include
    private String name;

    @NotNull
    @Past
    private LocalDate birthDate;

    @Column(columnDefinition = "text")
    private String about;

    @Valid
    @NotNull
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "profile_id", nullable = false)
    private Set<UserSportEntity> sports;

    @Valid
    @NotNull
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "profile_id", nullable = false)
    private Set<UserGymEntity> gyms;

    @Positive
    @Max(MAX_HOURLY_RATE)
    private Integer hourlyRate;

    @NotNull
    private Instant updatedAt;

    public UserProfileEntity(Long id, long userId, String name, LocalDate birthDate, String about,
                       Set<UserSportEntity> sports, Set<UserGymEntity> gyms, Instant updatedAt) {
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

    public static UserProfileEntity create(long userId, String name, LocalDate birthDate, String about) {
        return new UserProfileEntity(null, userId, name, birthDate, about, Set.of(), Set.of(), Instant.now());
    }

    public void edit(String newName, LocalDate newBirthDate, String newAbout) {
        this.name = checkName(newName);
        this.birthDate = checkBirthDate(newBirthDate);
        this.about = normalizeAbout(newAbout);
        touch();
    }

    public void replaceSports(Collection<UserSportEntity> newSports) {
        Collection<UserSportEntity> wanted = newSports == null ? Set.of() : newSports;
        sports.removeIf(sport -> !wanted.contains(sport));
        for (UserSportEntity sport : wanted) {
            sports.stream()
                    .filter(sport::equals)
                    .findFirst()
                    .ifPresentOrElse(existing -> existing.changeLevel(sport.getLevel()), () -> sports.add(sport));
        }
        touch();
    }

    public void replaceGyms(Collection<UserGymEntity> newGyms) {
        Collection<UserGymEntity> wanted = newGyms == null ? Set.of() : newGyms;
        gyms.removeIf(gym -> !wanted.contains(gym));
        gyms.addAll(wanted);
        touch();
    }

    public int getAge() {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    public Set<UserSportEntity> getSports() {
        return Collections.unmodifiableSet(sports);
    }

    public Set<UserGymEntity> getGyms() {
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
