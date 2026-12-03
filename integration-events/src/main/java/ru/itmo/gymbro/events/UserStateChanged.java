package ru.itmo.gymbro.events;

public record UserStateChanged(EventMetadata metadata, long userId, boolean active,
                               boolean deleted, String role) implements IntegrationEvent {
    @Override public String topic() { return Topics.USER_EVENTS; }
    @Override public String key() { return Long.toString(userId); }
}
