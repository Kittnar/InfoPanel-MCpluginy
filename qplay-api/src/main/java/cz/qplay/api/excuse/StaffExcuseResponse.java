package cz.qplay.api.excuse;

import lombok.Builder;

import java.time.Instant;
import java.time.LocalDate;

@Builder
public record StaffExcuseResponse(
        Long id,
        String staffUuid,
        String staffNick,
        LocalDate dateFrom,
        LocalDate dateTo,
        String reason,
        Instant createdAt,
        boolean acknowledged,
        String acknowledgedByNick
) {
}
