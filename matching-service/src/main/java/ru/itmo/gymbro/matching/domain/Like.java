package ru.itmo.gymbro.matching.domain;

import java.time.Instant;

public record Like(Long id, long fromUserId, long toUserId, Instant createdAt) {
    public Like {
        if (fromUserId <= 0 || toUserId <= 0 || fromUserId == toUserId || createdAt == null) {
            throw new IllegalArgumentException("Лайк должен связывать двух разных пользователей");
        }
    }

    public static Like from(long fromUserId, long toUserId) {
        return new Like(null, fromUserId, toUserId, Instant.now());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Like like
                && fromUserId == like.fromUserId && toUserId == like.toUserId;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(fromUserId) * 31 + Long.hashCode(toUserId);
    }
}
