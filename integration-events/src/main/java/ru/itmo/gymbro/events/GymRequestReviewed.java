package ru.itmo.gymbro.events;

public record GymRequestReviewed(EventMetadata metadata, long requestId, long authorId,
                                 boolean approved) implements IntegrationEvent {
    @Override public String topic() { return Topics.GYM_REQUEST_EVENTS; }
    @Override public String key() { return Long.toString(requestId); }
}
