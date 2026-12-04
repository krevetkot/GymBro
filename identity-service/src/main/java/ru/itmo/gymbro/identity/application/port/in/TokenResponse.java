package ru.itmo.gymbro.identity.application.port.in;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
