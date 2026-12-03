package ru.itmo.gymbro.events;

public interface EventPublisher {
    void publish(IntegrationEvent event);
}
