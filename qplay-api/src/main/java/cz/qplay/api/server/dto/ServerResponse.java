package cz.qplay.api.server.dto;

import lombok.Builder;

import java.time.Instant;

/**
 * Odpovídá polím zobrazovaným na detailu serveru v panelu. RCON heslo se
 * sem záměrně nedává (stejně jako se players.password_hash nedává do
 * PlayerProfileResponse) - jestli je nastavené, se pozná podle
 * {@code rconConfigured}.
 */
@Builder
public record ServerResponse(
        Long id,
        String serverUuid,
        String name,
        String hostLabel,
        String ip,
        Integer port,
        Integer rconPort,
        boolean rconConfigured,
        String logFilePath,
        String javaVersion,
        String agentVersion,
        boolean autostart,
        String status,
        Instant startedAt,
        Long uptimeSeconds,
        boolean reachable,
        Instant createdAt,
        Instant updatedAt
) {
}
