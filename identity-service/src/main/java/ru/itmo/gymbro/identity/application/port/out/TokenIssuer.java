package ru.itmo.gymbro.identity.application.port.out;

import ru.itmo.gymbro.identity.application.port.in.TokenResponse;
import ru.itmo.gymbro.identity.domain.User;

/** Выдаёт токен доступа; сценарий входа не знает, что это JWT. */
public interface TokenIssuer {
    TokenResponse issue(User user);
}
