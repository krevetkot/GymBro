package ru.itmo.gymbro.matching.application.port.out;

import java.util.Set;

public interface ProfileDirectory {

    FeedCandidates findFeedCandidates(long viewerUserId, Set<Long> excludedUserIds, int page, int size);
}
