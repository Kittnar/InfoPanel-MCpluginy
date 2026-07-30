package cz.qplay.api.dto;

import lombok.Builder;

@Builder
public record StaffStatsResponse(
        int ticketsCount,
        int avgMessageLength,
        double avgRating,
        int ratingCount,
        int screenshares,
        int permabans,
        int permaunbans,
        int tempbans,
        int tempunbans,
        int mutes,
        int unmutes,
        long coinsEarned
) {
    public static StaffStatsResponse empty() {
        return StaffStatsResponse.builder()
                .ticketsCount(0).avgMessageLength(0).avgRating(0).ratingCount(0)
                .screenshares(0).permabans(0).permaunbans(0).tempbans(0).tempunbans(0)
                .mutes(0).unmutes(0).coinsEarned(0)
                .build();
    }
}
