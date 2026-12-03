package ru.itmo.gymbro.catalog.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.Instant;
import java.util.Objects;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ToString(onlyExplicitlyIncluded = true)
public class GymRequest {

    @ToString.Include
    private Long id;

    @ToString.Include(name = "author")
    private long authorId;

    private String name;

    private String city;

    private String address;

    @ToString.Include
    private RequestStatus status;

    private Long reviewedBy;

    private Long gymId;

    private Instant createdAt;

    public GymRequest(Long id, long authorId, String name, String city, String address,
                      RequestStatus status, Long reviewedBy, Long gymId, Instant createdAt) {
        if (authorId <= 0) {
            throw new IllegalArgumentException("Заявка должна иметь автора");
        }
        if (status == null) {
            throw new IllegalArgumentException("Статус заявки обязателен");
        }
        if (status != RequestStatus.PENDING && reviewedBy == null) {
            throw new IllegalArgumentException("Рассмотренная заявка должна содержать администратора");
        }
        if (status == RequestStatus.APPROVED && gymId == null) {
            throw new IllegalArgumentException("Одобренная заявка должна ссылаться на созданный зал");
        }
        if (status != RequestStatus.APPROVED && gymId != null) {
            throw new IllegalArgumentException("Ссылка на зал допустима только у одобренной заявки");
        }
        this.id = id;
        this.authorId = authorId;
        this.name = checkText(name, "Название зала обязательно");
        this.city = checkText(city, "Город обязателен");
        this.address = checkText(address, "Адрес обязателен");
        this.status = status;
        this.reviewedBy = reviewedBy;
        this.gymId = gymId;
        this.createdAt = createdAt == null ? Instant.now() : createdAt;
    }

    public static GymRequest submit(long authorId, String name, String city, String address) {
        return new GymRequest(null, authorId, name, city, address,
                RequestStatus.PENDING, null, null, Instant.now());
    }

    public void approve(long adminId, long createdGymId) {
        requirePending();
        this.status = RequestStatus.APPROVED;
        this.reviewedBy = adminId;
        this.gymId = createdGymId;
    }

    public void reject(long adminId) {
        requirePending();
        this.status = RequestStatus.REJECTED;
        this.reviewedBy = adminId;
    }

    public Gym toGym() {
        return Gym.of(name, city, address);
    }

    public boolean isPending() {
        return status == RequestStatus.PENDING;
    }

    private void requirePending() {
        if (status != RequestStatus.PENDING) {
            throw new IllegalStateException("Заявка уже рассмотрена");
        }
    }

    private static String checkText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof GymRequest request)) {
            return false;
        }
        return id != null && id.equals(request.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
