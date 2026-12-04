package ru.itmo.gymbro.catalog.application.port.out;

import java.util.Arrays;

public record UserSnapshot(long id, boolean active, Role role) {

    public boolean hasAnyRole(Role... roles) {
        return Arrays.asList(roles).contains(role);
    }
}
