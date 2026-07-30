package cz.qplay.api.dto;

import lombok.Builder;

@Builder
public record LeaderboardEntryResponse(
        int rank,
        String nick,
        long value
) {
}
