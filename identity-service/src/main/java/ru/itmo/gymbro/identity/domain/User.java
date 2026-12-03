package ru.itmo.gymbro.identity.domain;

import java.time.Instant;

public class User {
    private final Long id;
    private String email;
    private String password;
    private Role role;
    private UserStatus status;
    private final Instant createdAt;
    private boolean deleted;

    public User(Long id, String email, String password, Role role, UserStatus status, Instant createdAt, boolean deleted) {
        this.id = id;
        changeEmail(email);
        changePassword(password);
        changeRole(role);
        if (status == null) throw new IllegalArgumentException("Статус обязателен");
        this.status = status;
        this.createdAt = createdAt == null ? Instant.now() : createdAt;
        this.deleted = deleted;
    }

    public static User register(String email, String password, Role role) {
        return new User(null, email, password, role, UserStatus.ACTIVE, Instant.now(), false);
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public Role getRole() { return role; }
    public UserStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public boolean isDeleted() { return deleted; }

    public void changeEmail(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Email обязателен");
        this.email = value.trim().toLowerCase();
    }

    public void changePassword(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Пароль обязателен");
        this.password = value;
    }

    public void changeRole(Role value) {
        if (value == null) throw new IllegalArgumentException("Роль обязательна");
        this.role = value;
    }

    public void ban() { status = UserStatus.BANNED; }
    public void activate() { status = UserStatus.ACTIVE; }
    public void delete() { deleted = true; }
    public boolean isActive() { return !deleted && status == UserStatus.ACTIVE; }
    public boolean isAdmin() { return role == Role.ADMIN; }
}
