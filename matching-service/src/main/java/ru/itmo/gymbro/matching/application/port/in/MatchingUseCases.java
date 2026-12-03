package ru.itmo.gymbro.matching.application.port.in;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import ru.itmo.gymbro.matching.application.result.LikeResponse;
import ru.itmo.gymbro.matching.application.result.MatchResponse;
import ru.itmo.gymbro.profile.api.ProfileSnapshot;

public interface MatchingUseCases {

    public Slice<ProfileSnapshot> nextFeedCards(Pageable pageable);

    public LikeResponse like(long toUserId);

    public Page<MatchResponse> myMatches(Pageable pageable);
}
