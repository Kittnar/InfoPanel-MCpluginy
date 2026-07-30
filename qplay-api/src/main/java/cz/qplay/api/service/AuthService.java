package cz.qplay.api.service;

import cz.qplay.api.config.JwtProperties;
import cz.qplay.api.config.RoleProperties;
import cz.qplay.api.domain.AuditLog;
import cz.qplay.api.domain.PanelSession;
import cz.qplay.api.domain.Player;
import cz.qplay.api.exception.ApiException;
import cz.qplay.api.repository.AuditLogJpaRepository;
import cz.qplay.api.repository.PanelSessionJpaRepository;
import cz.qplay.api.repository.PlayerJpaRepository;
import cz.qplay.api.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class AuthService {

    private final PlayerJpaRepository players;
    private final AuditLogJpaRepository auditLog;
    private final PanelSessionJpaRepository sessions;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RoleProperties roleProperties;
    private final JwtProperties jwtProperties;

    public AuthService(PlayerJpaRepository players, AuditLogJpaRepository auditLog,
                        PanelSessionJpaRepository sessions, PasswordEncoder passwordEncoder,
                        JwtService jwtService, RoleProperties roleProperties, JwtProperties jwtProperties) {
        this.players = players;
        this.auditLog = auditLog;
        this.sessions = sessions;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.roleProperties = roleProperties;
        this.jwtProperties = jwtProperties;
    }

    @Transactional
    public String login(String email, String rawPassword, String ip, String userAgent) {
        Player player = players.findByEmailIgnoreCase(email)
                .orElseThrow(() -> ApiException.unauthorized("Nesprávný email nebo heslo."));

        if (player.getPasswordHash() == null
                || !passwordEncoder.matches(rawPassword, player.getPasswordHash())) {
            throw ApiException.unauthorized("Nesprávný email nebo heslo.");
        }

        if (!player.isAllowForeignCountry()) {
            // GeoIP ověření podle 'ip' se doplní podle konkrétního poskytovatele
            // (MaxMind GeoLite2 apod.) - přepínač v profilu už na to reaguje.
        }

        Instant now = Instant.now();
        String sessionId = UUID.randomUUID().toString();
        sessions.save(PanelSession.builder()
                .sessionId(sessionId)
                .playerUuid(player.getUuid())
                .ip(ip)
                .userAgent(userAgent)
                .createdAt(now)
                .expiresAt(now.plusSeconds(jwtProperties.accessTokenTtlMinutes() * 60))
                .revoked(false)
                .build());

        auditLog.save(AuditLog.builder()
                .playerUuid(player.getUuid())
                .action("PANEL_LOGIN")
                .ip(ip)
                .createdAt(now)
                .build());

        var authorities = roleProperties.authoritiesFor(player.getGroupName());
        return jwtService.generateAccessToken(player.getUuid(), player.getNick(), sessionId, authorities);
    }

    @Transactional
    public void logout(String sessionId) {
        if (sessionId == null) {
            return;
        }
        sessions.findBySessionId(sessionId).ifPresent(session -> {
            session.setRevoked(true);
            session.setRevokedAt(Instant.now());
            sessions.save(session);
        });
    }
}
