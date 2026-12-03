package ru.itmo.gymbro.identity.application.port.out;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.itmo.gymbro.identity.domain.User;
import ru.itmo.gymbro.identity.domain.Role;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserStore {
    Optional<User> findByIdAndDeletedFalse(long id);
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    Page<User> findAllByDeletedFalse(Pageable pageable);
    List<User> findAllByIdInAndRoleAndDeletedFalse(Collection<Long> ids, Role role);
    List<Long> findActiveIds(Collection<Long> ids);
    User save(User user);
}
