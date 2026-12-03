package ru.itmo.gymbro.events;

public record UserDeleted(EventMetadata metadata, long userId) implements IntegrationEvent {
    @Override public String topic() { return Topics.USER_EVENTS; }
    @Override public String key() { return Long.toString(userId); }
}
