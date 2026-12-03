package ru.itmo.gymbro.events;

public record CertificateReviewed(EventMetadata metadata, long certificateId, long trainerId,
                                  boolean approved) implements IntegrationEvent {
    @Override public String topic() { return Topics.CERTIFICATE_EVENTS; }
    @Override public String key() { return Long.toString(certificateId); }
}
