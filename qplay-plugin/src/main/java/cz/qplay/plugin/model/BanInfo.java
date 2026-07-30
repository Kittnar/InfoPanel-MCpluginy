package cz.qplay.plugin.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Neměnná projekce řádku tabulky {@code bans} používaná uvnitř pluginu.
 * Stejnou tabulku (typ BAN | MUTE) používá i qplay-api pro obrazovky
 * "Blacklist" a "Unbany".
 */
public record BanInfo(
        long id,
        UUID playerUuid,
        String type,
        String reason,
        UUID moderatorUuid,
        Instant createdAt,
        Instant expiresAt,
        boolean revoked,
        String revokeReason
) {

    public boolean isPermanent() {
        return expiresAt == null;
    }

    public boolean isActive() {
        if (revoked) {
            return false;
        }
        return expiresAt == null || expiresAt.isAfter(Instant.now());
    }
}
