package ru.itmo.gymbro.identity.application.port.in;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import reactor.core.publisher.Mono;
import ru.itmo.gymbro.identity.domain.Role;
import ru.itmo.gymbro.identity.domain.User;

public interface UserUseCases {

    public default Mono<User> register(String email, String password) {
        return register(email, password, Role.USER);
    }

    public Mono<User> register(String email, String password, Role role);

    public Mono<User> getById(long id);

    public Mono<Page<User>> getPage(Pageable pageable);

    public Mono<User> update(long id, String newEmail, String newPassword);

    public Mono<Void> delete(long id);

    public Mono<User> changeRole(long id, Role role);
}
