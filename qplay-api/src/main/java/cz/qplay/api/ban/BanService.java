package cz.qplay.api.ban;

import cz.qplay.api.domain.AuditLog;
import cz.qplay.api.domain.Player;
import cz.qplay.api.exception.ApiException;
import cz.qplay.api.repository.AuditLogJpaRepository;
import cz.qplay.api.repository.PlayerJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Bany a muty (obrazovky "Blacklist" a "Unbany"). Do stejné tabulky
 * {@code bans} nahlíží při přihlašování/chatu i qplay-plugin - proto se sem
 * ukládají výhradně typy BAN a MUTE, žádné jiné.
 */
@Service
public class BanService {

    private static final String TYPE_BAN = "BAN";
    private static final String TYPE_MUTE = "MUTE";

    private final BanJpaRepository bans;
    private final PlayerJpaRepository players;
    private final AuditLogJpaRepository auditLog;

    public BanService(BanJpaRepository bans, PlayerJpaRepository players, AuditLogJpaRepository auditLog) {
        this.bans = bans;
        this.players = players;
        this.auditLog = auditLog;
    }

    @Transactional
    public BanResponse create(String moderatorUuid, CreateBanRequest request) {
        Player target = resolveTarget(request.playerNick(), request.playerUuid());
        String type = normalizeType(request.type());
        Long durationHours = request.durationHours();
        if (durationHours != null && durationHours <= 0) {
            throw ApiException.badRequest("Doba trvání musí být kladné číslo hodin.");
        }

        Instant now = Instant.now();
        Ban ban = Ban.builder()
                .playerUuid(target.getUuid())
                .type(type)
                .reason(request.reason())
                .moderatorUuid(moderatorUuid)
                .createdAt(now)
                .expiresAt(durationHours == null ? null : now.plus(durationHours, ChronoUnit.HOURS))
                .revoked(false)
                .build();
        bans.save(ban);

        auditLog.save(AuditLog.builder()
                .playerUuid(target.getUuid())
                .action(type.equals(TYPE_MUTE) ? "MUTE_CREATED" : "BAN_CREATED")
                .detail(request.reason())
                .createdAt(now)
                .build());

        return toResponse(ban, nickCache());
    }

    @Transactional(readOnly = true)
    public List<BanResponse> activeBansFor(String playerUuid) {
        Map<String, String> cache = nickCache();
        return bans.findByPlayerUuidOrderByCreatedAtDesc(playerUuid).stream()
                .filter(Ban::isActive)
                .map(b -> toResponse(b, cache))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BanResponse> historyFor(String playerUuid) {
        Map<String, String> cache = nickCache();
        return bans.findByPlayerUuidOrderByCreatedAtDesc(playerUuid).stream()
                .map(b -> toResponse(b, cache))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BanResponse> listActive(String type) {
        String normalized = type == null || type.isBlank() ? null : normalizeType(type);
        Map<String, String> cache = nickCache();
        return bans.findActive(normalized, Instant.now()).stream()
                .map(b -> toResponse(b, cache))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BanResponse> listAll() {
        Map<String, String> cache = nickCache();
        return bans.findAllByOrderByCreatedAtDesc().stream()
                .map(b -> toResponse(b, cache))
                .toList();
    }

    @Transactional
    public BanResponse revoke(Long id, String moderatorUuid, String reason) {
        Ban ban = bans.findById(id).orElseThrow(() -> ApiException.notFound("Záznam nenalezen."));
        if (ban.isRevoked()) {
            throw ApiException.conflict("Tento záznam už byl zrušen.");
        }
        Instant now = Instant.now();
        ban.setRevoked(true);
        ban.setRevokedBy(moderatorUuid);
        ban.setRevokedAt(now);
        ban.setRevokeReason(reason);
        bans.save(ban);

        auditLog.save(AuditLog.builder()
                .playerUuid(ban.getPlayerUuid())
                .action(TYPE_MUTE.equals(ban.getType()) ? "MUTE_REVOKED" : "BAN_REVOKED")
                .detail(reason)
                .createdAt(now)
                .build());

        return toResponse(ban, nickCache());
    }

    private Player resolveTarget(String nick, String uuid) {
        if (uuid != null && !uuid.isBlank()) {
            return players.findById(uuid.trim())
                    .orElseThrow(() -> ApiException.notFound("Hráč s UUID '" + uuid + "' nenalezen."));
        }
        if (nick != null && !nick.isBlank()) {
            return players.findByNickIgnoreCase(nick.trim())
                    .orElseThrow(() -> ApiException.notFound("Hráč '" + nick + "' nenalezen."));
        }
        throw ApiException.badRequest("Musíš zadat nick nebo UUID hráče.");
    }

    private String normalizeType(String raw) {
        String type = raw == null ? "" : raw.trim().toUpperCase();
        if (!type.equals(TYPE_BAN) && !type.equals(TYPE_MUTE)) {
            throw ApiException.badRequest("Typ musí být BAN nebo MUTE.");
        }
        return type;
    }

    /** Jednoduchá cache nicků pro mapování jednoho seznamu - vyhne se zbytečným opakovaným dotazům. */
    private Map<String, String> nickCache() {
        return new HashMap<>();
    }

    private String nickFor(String uuid, Map<String, String> cache) {
        if (uuid == null) {
            return null;
        }
        return cache.computeIfAbsent(uuid, u -> players.findById(u).map(Player::getNick).orElse(null));
    }

    private BanResponse toResponse(Ban ban, Map<String, String> cache) {
        return BanResponse.builder()
                .id(ban.getId())
                .playerUuid(ban.getPlayerUuid())
                .playerNick(nickFor(ban.getPlayerUuid(), cache))
                .type(ban.getType())
                .reason(ban.getReason())
                .moderatorUuid(ban.getModeratorUuid())
                .moderatorNick(nickFor(ban.getModeratorUuid(), cache))
                .createdAt(ban.getCreatedAt())
                .expiresAt(ban.getExpiresAt())
                .permanent(ban.isPermanent())
                .revoked(ban.isRevoked())
                .revokedBy(ban.getRevokedBy())
                .revokedByNick(nickFor(ban.getRevokedBy(), cache))
                .revokedAt(ban.getRevokedAt())
                .revokeReason(ban.getRevokeReason())
                .active(ban.isActive())
                .build();
    }
}
