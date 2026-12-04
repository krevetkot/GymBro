package ru.itmo.gymbro.matching.application.port.in;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import ru.itmo.gymbro.matching.domain.Like;
import ru.itmo.gymbro.matching.domain.Match;

import java.time.Instant;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class LikeResponse {

    private final long toUserId;
    private final Instant likedAt;
    private final boolean matched;
    private final Long matchId;

    public static LikeResponse oneSided(Like like) {
        return new LikeResponse(like.toUserId(), like.createdAt(), false, null);
    }

    public static LikeResponse matched(Like like, Match match) {
        return new LikeResponse(like.toUserId(), like.createdAt(), true, match.id());
    }
}
