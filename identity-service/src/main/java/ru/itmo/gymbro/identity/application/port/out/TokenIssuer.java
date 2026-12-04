package ru.itmo.gymbro.identity.application.port.out;

import ru.itmo.gymbro.identity.application.port.in.TokenResponse;
import ru.itmo.gymbro.identity.domain.User;

public interface TokenIssuer {
    TokenResponse issue(User user);
}
