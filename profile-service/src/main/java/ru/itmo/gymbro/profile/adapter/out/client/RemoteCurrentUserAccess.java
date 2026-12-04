package ru.itmo.gymbro.profile.adapter.out.client;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.itmo.gymbro.profile.application.port.out.UserDirectory;
import ru.itmo.gymbro.profile.application.port.out.UserSnapshot;
import ru.itmo.gymbro.shared.api.CurrentUserAccess;
import ru.itmo.gymbro.shared.api.CurrentUserProvider;
import ru.itmo.gymbro.shared.api.ForbiddenException;
import ru.itmo.gymbro.shared.api.NotFoundException;
import ru.itmo.gymbro.shared.api.UnauthorizedException;

@Component
@RequiredArgsConstructor
class RemoteCurrentUserAccess implements CurrentUserAccess {

    private final CurrentUserProvider currentUser;
    private final UserDirectory users;

    @Override
    public long requireActiveUser() {
        return activeCurrentUser().id();
    }

    @Override
    public long requireAdmin() {
        UserSnapshot user = activeCurrentUser();
        if (!user.admin()) {
            throw new ForbiddenException("Операция доступна только администратору");
        }
        return user.id();
    }

    @Override
    public long requireTrainer() {
        UserSnapshot user = activeCurrentUser();
        if (!user.isTrainer()) {
            throw new ForbiddenException("Цену занятия указывает только тренер с подтверждённым сертификатом");
        }
        return user.id();
    }

    private UserSnapshot activeCurrentUser() {
        long id = currentUser.currentUserId();
        UserSnapshot user;
        try {
            user = users.getSnapshot(id);
        } catch (NotFoundException exception) {
            throw new UnauthorizedException("Текущий пользователь не найден");
        }
        if (!user.active()) {
            throw new ForbiddenException("Пользователь заблокирован");
        }
        return user;
    }
}
