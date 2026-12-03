package ru.itmo.gymbro.notification.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

interface NotificationJpaRepository extends JpaRepository<NotificationEntity, Long> {
    Optional<NotificationEntity> findByEventIdAndRecipientId(UUID eventId, long recipientId);
    Optional<NotificationEntity> findByIdAndRecipientId(long id, long recipientId);
    Page<NotificationEntity> findAllByRecipientId(long recipientId, Pageable pageable);
}
