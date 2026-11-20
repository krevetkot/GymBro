package ru.itmo.gymbro.identity.api;

public record UserSnapshot(long id, boolean active, boolean admin, Role role) {

    public boolean isTrainer() {
        return role == Role.TRAINER;
    }
}
