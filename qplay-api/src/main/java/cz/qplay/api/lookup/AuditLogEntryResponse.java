package cz.qplay.api.lookup;

import lombok.Builder;

import java.time.Instant;

@Builder
public record AuditLogEntryResponse(
        Long id,
        String action,
        String detail,
        String ip,
        Instant createdAt
) {
}
