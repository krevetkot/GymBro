package ru.itmo.gymbro.profile.application.port.out;

import java.util.Set;

public interface UserDirectory {

    public UserSnapshot getSnapshot(long id);

    public Set<Long> trainerIds(Set<Long> ids);
}
