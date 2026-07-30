package cz.qplay.api.poll;

import lombok.Builder;

@Builder
public record PollOptionResult(
        Long id,
        String label,
        long votes,
        double percentage
) {
}
