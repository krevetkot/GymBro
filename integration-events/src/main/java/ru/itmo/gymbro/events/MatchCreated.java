package ru.itmo.gymbro.events;

public record MatchCreated(EventMetadata metadata, long matchId, long user1Id, long user2Id)
        implements IntegrationEvent {
    @Override public String topic() { return Topics.MATCH_EVENTS; }
    @Override public String key() { return Long.toString(matchId); }
}
