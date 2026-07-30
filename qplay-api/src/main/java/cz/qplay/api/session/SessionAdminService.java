package cz.qplay.api.session;

import cz.qplay.api.domain.AuditLog;
import cz.qplay.api.domain.PanelSession;
import cz.qplay.api.domain.Player;
import cz.qplay.api.exception.ApiException;
import cz.qplay.api.repository.AuditLogJpaRepository;
import cz.qplay.api.repository.PanelSessionJpaRepository;
import cz.qplay.api.repository.PlayerJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Přehled a správa panelových sezení (obrazovka "Sessiony") - admin tu může
 * kdykoliv odvolat i cizí sezení, viz {@link cz.qplay.api.security.JwtAuthFilter},
 * který odvolanou session okamžitě odmítne i s jinak platným JWT.
 */
@Service
public class SessionAdminService {

    private final PanelSessionJpaRepository sessions;
    private final PlayerJpaRepository players;
    private final AuditLogJpaRepository auditLog;

    public SessionAdminService(PanelSessionJpaRepository sessions, PlayerJpaRepository players,
                                AuditLogJpaRepository auditLog) {
        this.sessions = sessions;
        this.players = players;
        this.auditLog = auditLog;
    }

    @Transactional(readOnly = true)
    public List<SessionResponse> listAll() {
        List<PanelSession> all = sessions.findAllByOrderByCreatedAtDesc();

        List<String> playerUuids = all.stream().map(PanelSession::getPlayerUuid).distinct().toList();
        Map<String, String> nickByUuid = players.findAllById(playerUuids).stream()
                .collect(Collectors.toMap(Player::getUuid, Player::getNick));

        return all.stream().map(s -> toResponse(s, nickByUuid)).toList();
    }

    @Transactional
    public void revoke(String adminUuid, Long sessionId) {
        PanelSession session = sessions.findById(sessionId)
                .orElseThrow(() -> ApiException.notFound("Sezení nenalezeno."));
        if (session.isRevoked()) {
            throw ApiException.conflict("Toto sezení je už odvolané.");
        }

        session.setRevoked(true);
        session.setRevokedAt(Instant.now());
        sessions.save(session);

        String adminNick = players.findById(adminUuid).map(Player::getNick).orElse(adminUuid);
        auditLog.save(AuditLog.builder()
                .playerUuid(session.getPlayerUuid())
                .action("SESSION_REVOKED")
                .detail("Sezení odvolal admin " + adminNick)
                .createdAt(Instant.now())
                .build());
    }

    private SessionResponse toResponse(PanelSession s, Map<String, String> nickByUuid) {
        return SessionResponse.builder()
                .id(s.getId())
                .playerUuid(s.getPlayerUuid())
                .playerNick(nickByUuid.getOrDefault(s.getPlayerUuid(), "?"))
                .ip(s.getIp())
                .userAgent(s.getUserAgent())
                .createdAt(s.getCreatedAt())
                .expiresAt(s.getExpiresAt())
                .revoked(s.isRevoked())
                .revokedAt(s.getRevokedAt())
                .build();
    }
}
