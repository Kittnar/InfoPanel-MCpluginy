package cz.qplay.api.service;

import cz.qplay.api.domain.AuditLog;
import cz.qplay.api.domain.Player;
import cz.qplay.api.dto.ChangeNickRequest;
import cz.qplay.api.dto.ChangePasswordRequest;
import cz.qplay.api.dto.PlayerProfileResponse;
import cz.qplay.api.dto.UpdateTogglesRequest;
import cz.qplay.api.exception.ApiException;
import cz.qplay.api.repository.AuditLogJpaRepository;
import cz.qplay.api.repository.PlayerJpaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class PlayerService {

    private final PlayerJpaRepository players;
    private final AuditLogJpaRepository auditLog;
    private final PasswordEncoder passwordEncoder;

    public PlayerService(PlayerJpaRepository players, AuditLogJpaRepository auditLog,
                          PasswordEncoder passwordEncoder) {
        this.players = players;
        this.auditLog = auditLog;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public PlayerProfileResponse getProfile(String uuid) {
        Player player = requirePlayer(uuid);
        return PlayerMapper.toProfile(player);
    }

    @Transactional
    public PlayerProfileResponse updateToggles(String uuid, UpdateTogglesRequest request) {
        Player player = requirePlayer(uuid);
        if (request.allowPasswordlessLogin() != null) {
            player.setAllowPasswordlessLogin(request.allowPasswordlessLogin());
        }
        if (request.allowForeignCountry() != null) {
            player.setAllowForeignCountry(request.allowForeignCountry());
        }
        if (request.allowEmailNotifications() != null) {
            player.setAllowEmailNotifications(request.allowEmailNotifications());
        }
        players.save(player);
        logAction(uuid, "TOGGLES_UPDATED", null);
        return PlayerMapper.toProfile(player);
    }

    @Transactional
    public void changePassword(String uuid, ChangePasswordRequest request) {
        Player player = requirePlayer(uuid);
        if (player.getPasswordHash() != null
                && !passwordEncoder.matches(request.currentPassword(), player.getPasswordHash())) {
            throw ApiException.badRequest("Současné heslo není správné.");
        }
        player.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        players.save(player);
        logAction(uuid, "PASSWORD_CHANGED", null);
    }

    @Transactional
    public PlayerProfileResponse changeNick(String uuid, ChangeNickRequest request) {
        Player player = requirePlayer(uuid);
        if (!player.getNick().equalsIgnoreCase(request.newNick())
                && players.existsByNickIgnoreCase(request.newNick())) {
            throw ApiException.conflict("Nick '" + request.newNick() + "' je již obsazený.");
        }
        String oldNick = player.getNick();
        player.setNick(request.newNick());
        players.save(player);
        logAction(uuid, "NICK_CHANGED", oldNick + " -> " + request.newNick());
        return PlayerMapper.toProfile(player);
    }

    private Player requirePlayer(String uuid) {
        return players.findById(uuid)
                .orElseThrow(() -> ApiException.notFound("Hráč nenalezen."));
    }

    private void logAction(String uuid, String action, String detail) {
        auditLog.save(AuditLog.builder()
                .playerUuid(uuid)
                .action(action)
                .detail(detail)
                .createdAt(Instant.now())
                .build());
    }
}
