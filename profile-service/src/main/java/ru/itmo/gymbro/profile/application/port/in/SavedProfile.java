package ru.itmo.gymbro.profile.application.port.in;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.itmo.gymbro.profile.domain.UserProfile;

@Getter
@RequiredArgsConstructor
public class SavedProfile {

    private final UserProfile profile;
    private final boolean created;
}
