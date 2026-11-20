package ru.itmo.gymbro.identity.api;

import java.util.Arrays;

public record UserSnapshot(long id, boolean active, Role role) {

    public boolean hasAnyRole(Role... roles) {
        return Arrays.asList(roles).contains(role);
    }
}
