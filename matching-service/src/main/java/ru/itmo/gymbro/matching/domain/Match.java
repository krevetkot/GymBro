package ru.itmo.gymbro.matching.domain;

import java.time.Instant;

public record Match(Long id, long user1Id, long user2Id, Instant createdAt) {
    public Match {
        if (user1Id <= 0 || user1Id >= user2Id || createdAt == null) {
            throw new IllegalArgumentException("Мэтч должен связывать упорядоченную пару пользователей");
        }
    }

    public static Match between(long oneUserId, long anotherUserId) {
        if (oneUserId == anotherUserId) throw new IllegalArgumentException("Нельзя создать мэтч с самим собой");
        return new Match(null, Math.min(oneUserId, anotherUserId),
                Math.max(oneUserId, anotherUserId), Instant.now());
    }

    public long partnerOf(long userId) {
        if (user1Id == userId) return user2Id;
        if (user2Id == userId) return user1Id;
        throw new IllegalArgumentException("Пользователь не участвует в этом мэтче");
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Match match
                && user1Id == match.user1Id && user2Id == match.user2Id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(user1Id) * 31 + Long.hashCode(user2Id);
    }
}
