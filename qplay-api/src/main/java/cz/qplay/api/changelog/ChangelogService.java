package cz.qplay.api.changelog;

import cz.qplay.api.domain.Player;
import cz.qplay.api.exception.ApiException;
import cz.qplay.api.repository.PlayerJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;

/** Logika sekce "Changelog" - čtení novinek pro hráče a publikování pro adminy. */
@Service
public class ChangelogService {

    private static final Set<String> ALLOWED_TAGS = Set.of("NOVINKA", "ZMENA", "OPRAVA");
    private static final String DEFAULT_TAG = "ZMENA";

    private final ChangelogJpaRepository changelogEntries;
    private final PlayerJpaRepository players;

    public ChangelogService(ChangelogJpaRepository changelogEntries, PlayerJpaRepository players) {
        this.changelogEntries = changelogEntries;
        this.players = players;
    }

    @Transactional(readOnly = true)
    public List<ChangelogEntryResponse> list() {
        return changelogEntries.findAllByOrderByPublishedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ChangelogEntryResponse publish(String adminUuid, PublishChangelogRequest request) {
        String tag = normalizeTag(request.tag());

        ChangelogEntry entry = ChangelogEntry.builder()
                .title(request.title().trim())
                .body(request.body())
                .tag(tag)
                .publishedBy(adminUuid)
                .publishedAt(Instant.now())
                .build();
        entry = changelogEntries.save(entry);

        return toResponse(entry);
    }

    private String normalizeTag(String raw) {
        if (raw == null || raw.isBlank()) {
            return DEFAULT_TAG;
        }
        String tag = raw.trim().toUpperCase();
        if (!ALLOWED_TAGS.contains(tag)) {
            throw ApiException.badRequest("Neplatný typ záznamu.");
        }
        return tag;
    }

    private ChangelogEntryResponse toResponse(ChangelogEntry entry) {
        String publishedByNick = players.findById(entry.getPublishedBy())
                .map(Player::getNick)
                .orElse(null);

        return ChangelogEntryResponse.builder()
                .id(entry.getId())
                .title(entry.getTitle())
                .body(entry.getBody())
                .tag(entry.getTag())
                .publishedByNick(publishedByNick)
                .publishedAt(entry.getPublishedAt())
                .build();
    }
}
