package ru.itmo.gymbro.matching.application.port.out;

public record UserSnapshot(long id, boolean active, boolean admin) {
}
