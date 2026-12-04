package ru.itmo.gymbro.profile.application.port.out;

public record UserSnapshot(long id, boolean active, boolean admin, Role role) {

    public boolean isTrainer() {
        return role == Role.TRAINER;
    }
}
