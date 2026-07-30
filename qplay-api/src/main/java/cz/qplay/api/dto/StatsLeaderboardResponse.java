package cz.qplay.api.dto;

import lombok.Builder;

import java.util.List;

/** Data pro sekci "Statistiky" - žebříčky nejbohatších a nejaktivnějších hráčů. */
@Builder
public record StatsLeaderboardResponse(
        List<LeaderboardEntryResponse> topCoins,
        List<LeaderboardEntryResponse> topPlaytime,
        int myCoinsRank,
        long myCoins,
        int myPlaytimeRank,
        long myPlaytime
) {
}
