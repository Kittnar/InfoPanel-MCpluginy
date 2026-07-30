package cz.qplay.api.service;

import cz.qplay.api.domain.AuditLog;
import cz.qplay.api.domain.Player;
import cz.qplay.api.domain.VipCode;
import cz.qplay.api.dto.PlayerProfileResponse;
import cz.qplay.api.exception.ApiException;
import cz.qplay.api.repository.AuditLogJpaRepository;
import cz.qplay.api.repository.PlayerJpaRepository;
import cz.qplay.api.repository.VipCodeJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Aktivace VIP kódů z panelu ("Aktivovat VIP kód"). Kódy vytváří administrátoři
 * v sekci "VIP Kód generátor" ({@link cz.qplay.api.vip.VipAdminController}),
 * tato služba je jen spotřebovává a aplikuje jejich efekt na hráčův profil.
 */
@Service
public class VipService {

    private final VipCodeJpaRepository vipCodes;
    private final PlayerJpaRepository players;
    private final AuditLogJpaRepository auditLog;

    public VipService(VipCodeJpaRepository vipCodes, PlayerJpaRepository players, AuditLogJpaRepository auditLog) {
        this.vipCodes = vipCodes;
        this.players = players;
        this.auditLog = auditLog;
    }

    @Transactional
    public PlayerProfileResponse activate(String playerUuid, String rawCode) {
        VipCode code = vipCodes.findByCode(rawCode.trim().toUpperCase())
                .orElseThrow(() -> ApiException.notFound("VIP kód neexistuje."));

        if (code.isUsed()) {
            throw ApiException.conflict("Tento VIP kód už byl použit.");
        }

        Player player = players.findById(playerUuid)
                .orElseThrow(() -> ApiException.notFound("Hráč nenalezen."));

        player.setVipActive(true);
        if (code.getDurationDays() == null) {
            player.setVipExpiresAt(null); // navždy
        } else {
            Instant base = player.hasActiveVip() && player.getVipExpiresAt() != null
                    ? player.getVipExpiresAt()
                    : Instant.now();
            player.setVipExpiresAt(base.plus(code.getDurationDays(), ChronoUnit.DAYS));
        }
        player.setCoins(player.getCoins() + code.getCoinsBonus());
        player.setCrates(player.getCrates() + code.getCratesBonus());
        players.save(player);

        code.setUsedBy(playerUuid);
        code.setUsedAt(Instant.now());
        vipCodes.save(code);

        auditLog.save(AuditLog.builder()
                .playerUuid(playerUuid)
                .action("VIP_CODE_ACTIVATED")
                .detail(code.getCode())
                .createdAt(Instant.now())
                .build());

        return PlayerMapper.toProfile(player);
    }
}
