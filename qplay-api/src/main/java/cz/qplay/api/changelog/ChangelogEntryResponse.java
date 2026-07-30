package cz.qplay.api.changelog;

import lombok.Builder;

import java.time.Instant;

@Builder
public record ChangelogEntryResponse(
        Long id,
        String title,
        String body,
        String tag,
        String publishedByNick,
        Instant publishedAt
) {
}
