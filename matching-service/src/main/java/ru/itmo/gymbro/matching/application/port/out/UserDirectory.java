package ru.itmo.gymbro.matching.application.port.out;

import java.util.Set;

public interface UserDirectory {

    public UserSnapshot getSnapshot(long id);

    public Set<Long> activeUserIds(Set<Long> ids);
}
