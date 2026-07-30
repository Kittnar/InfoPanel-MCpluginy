package cz.qplay.api.admin;

import cz.qplay.api.domain.AuditLog;
import cz.qplay.api.domain.Player;
import cz.qplay.api.dto.PlayerProfileResponse;
import cz.qplay.api.exception.ApiException;
import cz.qplay.api.repository.AuditLogJpaRepository;
import cz.qplay.api.repository.PlayerJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Ruční udílení odměn hráčům adminem (obrazovka "Odměny") - coiny, crates a VIP
 * mimo standardní VIP kódy. Coiny/crates nikdy neklesnou pod nulu, VIP dny se
 * stackují stejně jako při aktivaci kódu (viz {@link cz.qplay.api.service.VipService}).
 */
@Service
public class AdminGrantService {

    private final PlayerJpaRepository players;
    private final AuditLogJpaRepository auditLog;

    public AdminGrantService(PlayerJpaRepository players, AuditLogJpaRepository auditLog) {
        this.players = players;
        this.auditLog = auditLog;
    }

    @Transactional
    public PlayerProfileResponse grant(String adminUuid, GrantRequest request) {
        if (request.coinsDelta() == null && request.cratesDelta() == null
                && request.vipDays() == null && !request.vipForever()) {
            throw ApiException.badRequest("Není co udělit - vyplň alespoň jedno pole.");
        }

        Player admin = players.findById(adminUuid)
                .orElseThrow(() -> ApiException.notFound("Admin nenalezen."));
        Player player = players.findByNickIgnoreCase(request.playerNick())
                .orElseThrow(() -> ApiException.notFound("Hráč '" + request.playerNick() + "' nenalezen."));

        List<String> grantedParts = new ArrayList<>();

        if (request.coinsDelta() != null && request.coinsDelta() != 0) {
            player.setCoins(Math.max(0, player.getCoins() + request.coinsDelta()));
            grantedParts.add(signed(request.coinsDelta()) + " coins");
        }

        if (request.cratesDelta() != null && request.cratesDelta() != 0) {
            player.setCrates(Math.max(0, player.getCrates() + request.cratesDelta()));
            grantedParts.add(signed(request.cratesDelta()) + " crates");
        }

        if (request.vipForever()) {
            player.setVipActive(true);
            player.setVipExpiresAt(null);
            grantedParts.add("VIP navždy");
        } else if (request.vipDays() != null && request.vipDays() != 0) {
            Instant base = player.hasActiveVip() && player.getVipExpiresAt() != null
                    ? player.getVipExpiresAt()
                    : Instant.now();
            Instant newExpiry = base.plus(request.vipDays(), ChronoUnit.DAYS);
            player.setVipExpiresAt(newExpiry);
            player.setVipActive(newExpiry.isAfter(Instant.now()));
            grantedParts.add(signed(request.vipDays()) + " dní VIP");
        }

        players.save(player);

        auditLog.save(AuditLog.builder()
                .playerUuid(player.getUuid())
                .action("ADMIN_GRANT")
                .detail("Admin " + admin.getNick() + " udělil: " + String.join(", ", grantedParts))
                .createdAt(Instant.now())
                .build());

        return toProfile(player);
    }

    private String signed(long value) {
        return value > 0 ? "+" + value : String.valueOf(value);
    }

    private PlayerProfileResponse toProfile(Player p) {
        return PlayerProfileResponse.builder()
                .uuid(p.getUuid())
                .nick(p.getNick())
                .email(p.getEmail())
                .groupName(p.getGroupName())
                .vipActive(p.hasActiveVip())
                .vipExpiresAt(p.getVipExpiresAt())
                .coins(p.getCoins())
                .crates(p.getCrates())
                .lastIp(p.getLastIp())
                .firstLogin(p.getFirstLogin())
                .lastLogin(p.getLastLogin())
                .playtimeSeconds(p.getPlaytimeSeconds())
                .allowPasswordlessLogin(p.isAllowPasswordlessLogin())
                .allowForeignCountry(p.isAllowForeignCountry())
                .allowEmailNotifications(p.isAllowEmailNotifications())
                .build();
    }
}
