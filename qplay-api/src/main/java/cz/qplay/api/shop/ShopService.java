package cz.qplay.api.shop;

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
import java.util.List;

/**
 * Obrazovka "Obchod" - hráči si za vlastní coiny kupují VIP dny nebo crates.
 * Žádná platební brána zde není zapojená, jde čistě o přesun herní měny.
 */
@Service
public class ShopService {

    private static final String TYPE_VIP_DAYS = "VIP_DAYS";
    private static final String TYPE_CRATES = "CRATES";
    private static final String TYPE_COINS = "COINS";

    private final ShopItemJpaRepository shopItems;
    private final ShopPurchaseJpaRepository purchases;
    private final PlayerJpaRepository players;
    private final AuditLogJpaRepository auditLog;

    public ShopService(ShopItemJpaRepository shopItems, ShopPurchaseJpaRepository purchases,
                        PlayerJpaRepository players, AuditLogJpaRepository auditLog) {
        this.shopItems = shopItems;
        this.purchases = purchases;
        this.players = players;
        this.auditLog = auditLog;
    }

    @Transactional(readOnly = true)
    public List<ShopItemResponse> listActive() {
        return shopItems.findByActiveTrueOrderBySortOrderAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public PurchaseResponse purchase(String playerUuid, Long itemId) {
        ShopItem item = shopItems.findById(itemId)
                .orElseThrow(() -> ApiException.notFound("Položka v obchodě nenalezena."));
        if (!item.isActive()) {
            throw ApiException.notFound("Položka v obchodě nenalezena.");
        }

        Player player = players.findById(playerUuid)
                .orElseThrow(() -> ApiException.notFound("Hráč nenalezen."));

        if (player.getCoins() < item.getPriceCoins()) {
            throw ApiException.conflict("Nemáš dostatek coinů.");
        }

        player.setCoins(player.getCoins() - item.getPriceCoins());
        applyEffect(player, item);
        players.save(player);

        Instant now = Instant.now();
        purchases.save(ShopPurchase.builder()
                .itemId(item.getId())
                .playerUuid(playerUuid)
                .pricePaid(item.getPriceCoins())
                .createdAt(now)
                .build());

        auditLog.save(AuditLog.builder()
                .playerUuid(playerUuid)
                .action("SHOP_PURCHASE")
                .detail(item.getName())
                .createdAt(now)
                .build());

        return PurchaseResponse.builder()
                .profile(toProfile(player))
                .item(toResponse(item))
                .build();
    }

    private void applyEffect(Player player, ShopItem item) {
        switch (item.getType()) {
            case TYPE_VIP_DAYS -> {
                player.setVipActive(true);
                Instant base = player.hasActiveVip() && player.getVipExpiresAt() != null
                        ? player.getVipExpiresAt()
                        : Instant.now();
                player.setVipExpiresAt(base.plus(item.getValue(), ChronoUnit.DAYS));
            }
            case TYPE_CRATES -> player.setCrates(player.getCrates() + item.getValue());
            case TYPE_COINS -> player.setCoins(player.getCoins() + item.getValue());
            default -> throw ApiException.badRequest("Neznámý typ položky v obchodě.");
        }
    }

    private ShopItemResponse toResponse(ShopItem item) {
        return ShopItemResponse.builder()
                .id(item.getId())
                .name(item.getName())
                .description(item.getDescription())
                .type(item.getType())
                .value(item.getValue())
                .priceCoins(item.getPriceCoins())
                .active(item.isActive())
                .build();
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
