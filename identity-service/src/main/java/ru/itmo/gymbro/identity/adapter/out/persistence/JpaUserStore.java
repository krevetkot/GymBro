package ru.itmo.gymbro.identity.adapter.out.persistence;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import ru.itmo.gymbro.identity.application.port.out.UserStore;
import ru.itmo.gymbro.identity.domain.User;
import ru.itmo.gymbro.identity.domain.Role;
import ru.itmo.gymbro.identity.domain.UserStatus;
import ru.itmo.gymbro.identity.repository.UserRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaUserStore implements UserStore {
    private final UserRepository repository;

    @Override public Optional<User> findByIdAndDeletedFalse(long id) {
        return repository.findByIdAndDeletedFalse(id).map(JpaUserStore::toDomain);
    }
    @Override public Optional<User> findByEmail(String email) {
        return repository.findByEmail(email).map(JpaUserStore::toDomain);
    }
    @Override public boolean existsByEmail(String email) { return repository.existsByEmail(email); }
    @Override public Page<User> findAllByDeletedFalse(Pageable pageable) {
        return repository.findAllByDeletedFalse(pageable).map(JpaUserStore::toDomain);
    }
    @Override public List<User> findAllByIdInAndRoleAndDeletedFalse(Collection<Long> ids, Role role) {
        return repository.findAllByIdInAndRoleAndDeletedFalse(ids, role).stream().map(JpaUserStore::toDomain).toList();
    }
    @Override public List<Long> findActiveIds(Collection<Long> ids) { return repository.findActiveIds(ids); }

    @Override public User save(User user) {
        ru.itmo.gymbro.identity.model.User entity = user.getId() == null
                ? new ru.itmo.gymbro.identity.model.User(null, user.getEmail(), user.getPassword(),
                    user.getRole(), user.getStatus(), user.getCreatedAt())
                : repository.findById(user.getId()).orElseThrow();
        if (user.getId() != null) {
            entity.changeEmail(user.getEmail());
            entity.changePassword(user.getPassword());
            entity.changeRole(user.getRole());
            if (user.getStatus() == UserStatus.BANNED) entity.ban(); else entity.activate();
            if (user.isDeleted()) entity.delete();
        }
        return toDomain(repository.save(entity));
    }

    private static User toDomain(ru.itmo.gymbro.identity.model.User entity) {
        return new User(entity.getId(), entity.getEmail(), entity.getPassword(), entity.getRole(),
                entity.getStatus(), entity.getCreatedAt(), entity.isDeleted());
    }
}
