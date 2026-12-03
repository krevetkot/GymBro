package ru.itmo.gymbro.matching.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class MatchingDomainTest {
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    @Test
    void likeIsDirectedAndCannotTargetTheSameUser() {
        Like like = Like.from(2, 3);
        assertThat(like).isEqualTo(new Like(5L, 2, 3, NOW)).hasSameHashCodeAs(new Like(5L, 2, 3, NOW));
        assertThat(like).isNotEqualTo(Like.from(3, 2));
        assertThatThrownBy(() -> Like.from(2, 2)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Like(null, 0, 3, NOW)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void matchOrdersThePairAndFindsPartner() {
        Match match = Match.between(7, 3);
        assertThat(match.user1Id()).isEqualTo(3);
        assertThat(match.user2Id()).isEqualTo(7);
        assertThat(match).isEqualTo(new Match(5L, 3, 7, NOW));
        assertThat(match.partnerOf(3)).isEqualTo(7);
        assertThat(match.partnerOf(7)).isEqualTo(3);
        assertThatThrownBy(() -> match.partnerOf(4)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Match.between(4, 4)).isInstanceOf(IllegalArgumentException.class);
    }
}
