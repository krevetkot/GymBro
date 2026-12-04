package ru.itmo.gymbro.events;

public interface IntegrationEvent {

    EventMetadata metadata();

    String topic();

    String key();
}
