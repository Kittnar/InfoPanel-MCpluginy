package cz.qplay.api.ban;

import lombok.Builder;

import java.time.Instant;

@Builder
public record BanResponse(
        Long id,
        String playerUuid,
        String playerNick,
        String type,
        String reason,
        String moderatorUuid,
        String moderatorNick,
        Instant createdAt,
        Instant expiresAt,
        boolean permanent,
        boolean revoked,
        String revokedBy,
        String revokedByNick,
        Instant revokedAt,
        String revokeReason,
        boolean active
) {
}
