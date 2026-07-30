package cz.qplay.api.voucher;

import cz.qplay.api.domain.AuditLog;
import cz.qplay.api.domain.Player;
import cz.qplay.api.dto.PlayerProfileResponse;
import cz.qplay.api.exception.ApiException;
import cz.qplay.api.repository.AuditLogJpaRepository;
import cz.qplay.api.repository.PlayerJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;

/**
 * Dárkové poukázky (obrazovka "Dárková poukázka"). Hráč do poukázky vloží
 * část vlastních coins/crates, dostane kód a ten může předat komukoliv mimo
 * panel (Discord, chat...) - druhý hráč si ho pak sám uplatní v panelu.
 * Žádné reálné peníze ani platební brána zde nefigurují.
 */
@Service
public class VoucherService {

    private static final String CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 12;

    private final GiftVoucherJpaRepository vouchers;
    private final PlayerJpaRepository players;
    private final AuditLogJpaRepository auditLog;
    private final SecureRandom random = new SecureRandom();

    public VoucherService(GiftVoucherJpaRepository vouchers, PlayerJpaRepository players, AuditLogJpaRepository auditLog) {
        this.vouchers = vouchers;
        this.players = players;
        this.auditLog = auditLog;
    }

    @Transactional
    public VoucherResponse create(String playerUuid, CreateVoucherRequest request) {
        long coinsAmount = request.coinsAmount();
        int cratesAmount = request.cratesAmount();
        if (coinsAmount <= 0 && cratesAmount <= 0) {
            throw ApiException.badRequest("Poukázka musí obsahovat aspoň nějaké coiny nebo crates.");
        }

        Player player = players.findById(playerUuid)
                .orElseThrow(() -> ApiException.notFound("Hráč nenalezen."));

        if (player.getCoins() < coinsAmount) {
            throw ApiException.conflict("Nemáš dostatek coinů.");
        }
        if (player.getCrates() < cratesAmount) {
            throw ApiException.conflict("Nemáš dostatek crates.");
        }

        player.setCoins(player.getCoins() - coinsAmount);
        player.setCrates(player.getCrates() - cratesAmount);
        players.save(player);

        Instant now = Instant.now();
        GiftVoucher voucher = GiftVoucher.builder()
                .code(generateUniqueCode())
                .createdBy(playerUuid)
                .coinsAmount(coinsAmount)
                .cratesAmount(cratesAmount)
                .message(request.message())
                .createdAt(now)
                .build();
        vouchers.save(voucher);

        auditLog.save(AuditLog.builder()
                .playerUuid(playerUuid)
                .action("GIFT_VOUCHER_CREATED")
                .detail(voucher.getCode())
                .createdAt(now)
                .build());

        return toResponse(voucher);
    }

    @Transactional(readOnly = true)
    public List<VoucherResponse> myVouchers(String playerUuid) {
        return vouchers.findByCreatedByOrderByCreatedAtDesc(playerUuid).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public RedeemResponse redeem(String playerUuid, String rawCode) {
        String code = rawCode == null ? "" : rawCode.trim().toUpperCase();
        GiftVoucher voucher = vouchers.findById(code)
                .orElseThrow(() -> ApiException.notFound("Poukázka neexistuje."));

        if (voucher.getRedeemedBy() != null) {
            throw ApiException.conflict("Tato poukázka už byla uplatněna.");
        }
        if (voucher.getCreatedBy().equals(playerUuid)) {
            throw ApiException.badRequest("Vlastní poukázku nemůžeš uplatnit.");
        }

        Player player = players.findById(playerUuid)
                .orElseThrow(() -> ApiException.notFound("Hráč nenalezen."));

        player.setCoins(player.getCoins() + voucher.getCoinsAmount());
        player.setCrates(player.getCrates() + voucher.getCratesAmount());
        players.save(player);

        Instant now = Instant.now();
        voucher.setRedeemedBy(playerUuid);
        voucher.setRedeemedAt(now);
        vouchers.save(voucher);

        auditLog.save(AuditLog.builder()
                .playerUuid(playerUuid)
                .action("GIFT_VOUCHER_REDEEMED")
                .detail(voucher.getCode())
                .createdAt(now)
                .build());

        return RedeemResponse.builder()
                .profile(toProfile(player))
                .coinsAmount(voucher.getCoinsAmount())
                .cratesAmount(voucher.getCratesAmount())
                .build();
    }

    private String generateUniqueCode() {
        String code;
        do {
            code = generateCode();
        } while (vouchers.existsById(code));
        return code;
    }

    private String generateCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(CODE_ALPHABET.charAt(random.nextInt(CODE_ALPHABET.length())));
        }
        return sb.toString();
    }

    private VoucherResponse toResponse(GiftVoucher voucher) {
        String redeemedByNick = voucher.getRedeemedBy() == null
                ? null
                : players.findById(voucher.getRedeemedBy()).map(Player::getNick).orElse(null);

        return VoucherResponse.builder()
                .code(voucher.getCode())
                .coinsAmount(voucher.getCoinsAmount())
                .cratesAmount(voucher.getCratesAmount())
                .message(voucher.getMessage())
                .createdAt(voucher.getCreatedAt())
                .redeemedByNick(redeemedByNick)
                .redeemedAt(voucher.getRedeemedAt())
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
