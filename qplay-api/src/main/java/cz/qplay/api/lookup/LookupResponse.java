package cz.qplay.api.lookup;

import cz.qplay.api.ban.BanResponse;
import cz.qplay.api.dto.PlayerProfileResponse;
import lombok.Builder;

import java.util.List;

/** Obrazovka "Lookup" - kompletní pohled na hráče pro moderátory/adminy. */
@Builder
public record LookupResponse(
        PlayerProfileResponse profile,
        List<String> roles,
        List<BanResponse> bans,
        List<AuditLogEntryResponse> auditLog
) {
}
