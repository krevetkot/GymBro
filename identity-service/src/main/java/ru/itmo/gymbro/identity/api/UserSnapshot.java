package ru.itmo.gymbro.identity.api;

import ru.itmo.gymbro.identity.model.Role;

public record UserSnapshot(long id, boolean active, boolean admin, Role role) {
}
