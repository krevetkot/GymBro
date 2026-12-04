package ru.itmo.gymbro.identity.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.itmo.gymbro.identity.domain.Role;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByIdAndDeletedFalse(long id);

    Page<UserEntity> findAllByDeletedFalse(Pageable pageable);

    @Query("SELECT user FROM UserEntity user WHERE user.email = LOWER(TRIM(:email))")
    public Optional<UserEntity> findByEmail(String email);

    @Query("SELECT (COUNT(user) > 0) FROM UserEntity user WHERE user.email = LOWER(TRIM(:email))")
    public boolean existsByEmail(String email);

    public List<UserEntity> findAllByIdInAndRoleAndDeletedFalse(Collection<Long> ids, Role role);

    @Query(value = "SELECT id FROM users WHERE id IN (:ids) AND status = 'ACTIVE' AND NOT deleted", nativeQuery = true)
    public List<Long> findActiveIds(Collection<Long> ids);
}
