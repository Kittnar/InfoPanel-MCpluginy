package cz.qplay.api.lookup;

import cz.qplay.api.ban.BanService;
import cz.qplay.api.config.RoleProperties;
import cz.qplay.api.domain.AuditLog;
import cz.qplay.api.domain.Player;
import cz.qplay.api.exception.ApiException;
import cz.qplay.api.repository.AuditLogJpaRepository;
import cz.qplay.api.repository.PlayerJpaRepository;
import cz.qplay.api.service.PlayerService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Obrazovka "Lookup" - hledání hráče podle nicku (nebo přímo UUID) a
 * zobrazení jeho profilu, historie banů/mutů a posledních záznamů v audit logu.
 */
@RestController
@RequestMapping("/api/admin/lookup")
@PreAuthorize("hasAuthority('MODERATOR')")
public class LookupController {

    private final PlayerJpaRepository players;
    private final PlayerService playerService;
    private final BanService banService;
    private final AuditLogJpaRepository auditLog;
    private final RoleProperties roleProperties;

    public LookupController(PlayerJpaRepository players, PlayerService playerService, BanService banService,
                             AuditLogJpaRepository auditLog, RoleProperties roleProperties) {
        this.players = players;
        this.playerService = playerService;
        this.banService = banService;
        this.auditLog = auditLog;
        this.roleProperties = roleProperties;
    }

    @GetMapping
    public LookupResponse lookup(@RequestParam String query) {
        String trimmed = query == null ? "" : query.trim();
        if (trimmed.isEmpty()) {
            throw ApiException.badRequest("Zadej nick nebo UUID hráče.");
        }

        Player player = players.findByNickIgnoreCase(trimmed)
                .or(() -> players.findById(trimmed))
                .orElseThrow(() -> ApiException.notFound("Hráč '" + trimmed + "' nebyl nalezen."));

        return LookupResponse.builder()
                .profile(playerService.getProfile(player.getUuid()))
                .roles(roleProperties.authoritiesFor(player.getGroupName()))
                .bans(banService.historyFor(player.getUuid()))
                .auditLog(auditLog.findTop25ByPlayerUuidOrderByCreatedAtDesc(player.getUuid()).stream()
                        .map(this::toLogResponse)
                        .toList())
                .build();
    }

    private AuditLogEntryResponse toLogResponse(AuditLog log) {
        return AuditLogEntryResponse.builder()
                .id(log.getId())
                .action(log.getAction())
                .detail(log.getDetail())
                .ip(log.getIp())
                .createdAt(log.getCreatedAt())
                .build();
    }
}
