package ru.itmo.gymbro.identity.application.port.in;

import ru.itmo.gymbro.identity.domain.Role;

public record UserSnapshot(long id, boolean active, boolean admin, Role role) {
}
