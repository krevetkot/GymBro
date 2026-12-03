package ru.itmo.gymbro.events;

public record CatalogItemDeleted(EventMetadata metadata, Kind kind, long itemId) implements IntegrationEvent {
    public enum Kind { SPORT, GYM }

    @Override public String topic() { return Topics.CATALOG_EVENTS; }
    @Override public String key() { return kind.name() + ":" + itemId; }
}
