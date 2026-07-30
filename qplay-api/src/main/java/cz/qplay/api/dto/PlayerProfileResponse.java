package cz.qplay.api.dto;

import lombok.Builder;

import java.time.Instant;

/** Odpovídá přesně poli zobrazovaným na obrazovce "Domů" v panelu. */
@Builder
public record PlayerProfileResponse(
        String uuid,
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
}
