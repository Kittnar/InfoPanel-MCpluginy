package cz.qplay.api.vip;

import lombok.Builder;

import java.time.Instant;

@Builder
public record VipCodeResponse(
        String code,
        Integer durationDays,
        long coinsBonus,
        int cratesBonus,
        String createdBy,
        Instant createdAt,
        boolean used,
        String usedBy,
        String usedByNick,
        Instant usedAt
) {
}
