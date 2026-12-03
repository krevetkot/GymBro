package ru.itmo.gymbro.notification.adapter.out.persistence;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import ru.itmo.gymbro.notification.application.port.out.NotificationStore;
import ru.itmo.gymbro.notification.domain.Notification;
import ru.itmo.gymbro.notification.application.NotificationPage;

@Repository
class JpaNotificationStore implements NotificationStore {
    private final NotificationJpaRepository repository;

    JpaNotificationStore(NotificationJpaRepository repository) { this.repository = repository; }

    @Override
    public Notification insertIfAbsent(Notification item) {
        return repository.findByEventIdAndRecipientId(item.eventId(), item.recipientId())
                .map(NotificationEntity::toDomain)
                .orElseGet(() -> repository.save(new NotificationEntity(item)).toDomain());
    }

    @Override
    public NotificationPage findByRecipient(long recipientId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size,
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id")));
        Page<Notification> result = repository.findAllByRecipientId(recipientId, pageable)
                .map(NotificationEntity::toDomain);
        return new NotificationPage(result.getContent(), result.getTotalElements());
    }

    @Override
    public Optional<Notification> findByIdAndRecipient(long id, long recipientId) {
        return repository.findByIdAndRecipientId(id, recipientId).map(NotificationEntity::toDomain);
    }

    @Override
    public Notification save(Notification item) {
        return repository.save(new NotificationEntity(item)).toDomain();
    }
}
