package ru.itmo.gymbro.identity.application;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import ru.itmo.gymbro.identity.application.port.in.TokenResponse;
import ru.itmo.gymbro.identity.application.port.out.TokenIssuer;
import ru.itmo.gymbro.identity.application.port.out.UserStore;
import ru.itmo.gymbro.shared.api.UnauthorizedException;
import ru.itmo.gymbro.shared.persistence.BlockingJpa;

@Service
@RequiredArgsConstructor
public class LoginService {

    private final UserStore users;
    private final PasswordEncoder passwords;
    private final BlockingJpa jpa;
    private final TokenIssuer tokens;

    public Mono<TokenResponse> login(String email, String password) {
        return jpa.read(() -> users.findByEmail(email).orElse(null))
                .filter(user -> user.isActive() && passwords.matches(password, user.getPassword()))
                .switchIfEmpty(Mono.error(new UnauthorizedException("Неверный email или пароль")))
                .map(tokens::issue);
    }
}
