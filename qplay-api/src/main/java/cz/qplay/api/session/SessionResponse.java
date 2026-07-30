package cz.qplay.api.session;

import lombok.Builder;

import java.time.Instant;

@Builder
public record SessionResponse(
        Long id,
        String playerUuid,
        String playerNick,
        String ip,
        String userAgent,
        Instant createdAt,
        Instant expiresAt,
        boolean revoked,
        Instant revokedAt
) {
}
