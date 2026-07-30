package cz.qplay.plugin.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Neměnná projekce řádku tabulky {@code players} používaná uvnitř pluginu.
 * Odpovídá sloupcům v {@code db/schema.sql}.
 */
public record PlayerData(
        UUID uuid,
        String nick,
        String email,
        String groupName,
        boolean vipActive,
        Instant vipExpiresAt,
        long coins,
        int crates,
        String lastIp,
        Instant firstLogin,
        Instant lastLogin,
        long playtimeSeconds,
        boolean allowPasswordlessLogin,
        boolean allowForeignCountry,
        boolean allowEmailNotifications
) {

    public boolean hasActiveVip() {
        if (!vipActive) {
            return false;
        }
        return vipExpiresAt == null || vipExpiresAt.isAfter(Instant.now());
    }
}
