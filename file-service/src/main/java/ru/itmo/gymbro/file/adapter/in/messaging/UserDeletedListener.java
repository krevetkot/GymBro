package ru.itmo.gymbro.file.adapter.in.messaging;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.itmo.gymbro.events.Topics;
import ru.itmo.gymbro.events.UserDeleted;
import ru.itmo.gymbro.file.application.FileService;

@Component
class UserDeletedListener {
    private final FileService files;

    UserDeletedListener(FileService files) { this.files = files; }

    @KafkaListener(topics = Topics.USER_EVENTS)
    void onUserDeleted(UserDeleted event) { files.deleteOwnedBy(event.userId()); }
}
