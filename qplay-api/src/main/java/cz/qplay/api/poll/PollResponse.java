package cz.qplay.api.poll;

import lombok.Builder;

import java.time.Instant;
import java.util.List;

@Builder
public record PollResponse(
        Long id,
        String question,
        Instant createdAt,
        Instant closesAt,
        boolean active,
        /** {@code true}, pokud lze v anketě ještě hlasovat (aktivní a neuzavřená časem). */
        boolean votingOpen,
        List<PollOptionResult> options,
        long totalVotes,
        boolean voted,
        Long votedOptionId
) {
}
