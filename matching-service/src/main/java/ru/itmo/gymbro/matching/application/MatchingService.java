package ru.itmo.gymbro.matching.application;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.itmo.gymbro.events.EventMetadata;
import ru.itmo.gymbro.events.EventPublisher;
import ru.itmo.gymbro.events.MatchCreated;
import ru.itmo.gymbro.matching.application.port.in.LikeResponse;
import ru.itmo.gymbro.matching.application.port.in.MatchResponse;
import ru.itmo.gymbro.matching.application.port.in.MatchingUseCases;
import ru.itmo.gymbro.matching.application.port.out.FeedCandidates;
import ru.itmo.gymbro.matching.application.port.out.LikeStore;
import ru.itmo.gymbro.matching.application.port.out.MatchStore;
import ru.itmo.gymbro.matching.application.port.out.ProfileDirectory;
import ru.itmo.gymbro.matching.application.port.out.ProfileSnapshot;
import ru.itmo.gymbro.matching.application.port.out.UserDirectory;
import ru.itmo.gymbro.matching.domain.Like;
import ru.itmo.gymbro.matching.domain.Match;
import ru.itmo.gymbro.shared.api.ConflictException;
import ru.itmo.gymbro.shared.api.CurrentUserAccess;
import ru.itmo.gymbro.shared.api.NotFoundException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
class MatchingService implements MatchingUseCases {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));

    private final CurrentUserAccess access;
    private final UserDirectory users;
    private final ProfileDirectory profiles;
    private final LikeStore likes;
    private final MatchStore matches;
    private final EventPublisher events;

    @Override
    public Slice<ProfileSnapshot> nextFeedCards(Pageable pageable) {
        long viewerId = access.requireActiveUser();
        Set<Long> excluded = new HashSet<>(likes.findLikedUserIds(viewerId));
        FeedCandidates candidates = profiles.findFeedCandidates(viewerId, excluded,
                pageable.getPageNumber(), pageable.getPageSize());
        Set<Long> active = users.activeUserIds(candidates.items().stream()
                .map(ProfileSnapshot::userId)
                .collect(Collectors.toSet()));
        List<ProfileSnapshot> visible = candidates.items().stream()
                .filter(candidate -> active.contains(candidate.userId()))
                .toList();
        return new SliceImpl<>(visible, PageRequest.of(candidates.page(), candidates.size()),
                candidates.hasNext());
    }

    @Override
    @Transactional
    public LikeResponse like(long toUserId) {
        long fromUserId = access.requireActiveUser();
        Like like = Like.from(fromUserId, toUserId);
        if (!users.getSnapshot(toUserId).active()) {
            throw new NotFoundException("Пользователь " + toUserId + " недоступен");
        }

        matches.lockPairUntilCommit(fromUserId, toUserId);
        if (likes.existsBetween(fromUserId, toUserId)) {
            throw new ConflictException("Вы уже лайкнули пользователя " + toUserId);
        }
        Like saved = likes.save(like);
        if (!likes.existsBetween(toUserId, fromUserId)) {
            return LikeResponse.oneSided(saved);
        }
        Match match = matches.findByPair(fromUserId, toUserId)
                .orElseGet(() -> {
                    Match created = matches.save(Match.between(fromUserId, toUserId));
                    events.publish(new MatchCreated(EventMetadata.of(1), created.id(),
                            created.user1Id(), created.user2Id()));
                    return created;
                });
        return LikeResponse.matched(saved, match);
    }

    @Override
    public Page<MatchResponse> myMatches(Pageable pageable) {
        long viewerId = access.requireActiveUser();
        return matches.findInvolving(viewerId,
                        PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), NEWEST_FIRST))
                .map(match -> MatchResponse.of(match, viewerId));
    }
}
