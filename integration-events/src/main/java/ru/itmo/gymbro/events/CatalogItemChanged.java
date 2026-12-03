package ru.itmo.gymbro.events;

public record CatalogItemChanged(EventMetadata metadata, CatalogItemDeleted.Kind kind, long itemId,
                                 String name, String city, String address) implements IntegrationEvent {
    @Override public String topic() { return Topics.CATALOG_EVENTS; }
    @Override public String key() { return kind.name() + ":" + itemId; }
}
