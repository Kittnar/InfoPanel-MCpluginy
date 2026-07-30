package cz.qplay.api.vip;

import cz.qplay.api.domain.AuditLog;
import cz.qplay.api.domain.Player;
import cz.qplay.api.domain.VipCode;
import cz.qplay.api.exception.ApiException;
import cz.qplay.api.repository.AuditLogJpaRepository;
import cz.qplay.api.repository.PlayerJpaRepository;
import cz.qplay.api.repository.VipCodeJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Generování a správa VIP kódů adminem (obrazovka "VIP Kód generátor").
 * Samotnou aktivaci kódu hráčem v panelu řeší {@link cz.qplay.api.service.VipService}.
 */
@Service
public class VipCodeAdminService {

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int SEGMENT_LENGTH = 4;
    private static final int MAX_GENERATE_ATTEMPTS = 20;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final VipCodeJpaRepository vipCodes;
    private final PlayerJpaRepository players;
    private final AuditLogJpaRepository auditLog;

    public VipCodeAdminService(VipCodeJpaRepository vipCodes, PlayerJpaRepository players,
                                AuditLogJpaRepository auditLog) {
        this.vipCodes = vipCodes;
        this.players = players;
        this.auditLog = auditLog;
    }

    @Transactional
    public List<VipCodeResponse> generate(String adminUuid, GenerateVipCodesRequest request) {
        Player admin = players.findById(adminUuid)
                .orElseThrow(() -> ApiException.notFound("Admin nenalezen."));

        List<VipCode> generated = new ArrayList<>();
        Instant now = Instant.now();
        for (int i = 0; i < request.count(); i++) {
            generated.add(VipCode.builder()
                    .code(generateUniqueCode())
                    .durationDays(request.durationDays())
                    .coinsBonus(request.coinsBonus())
                    .cratesBonus(request.cratesBonus())
                    .createdBy(admin.getNick())
                    .createdAt(now)
                    .build());
        }
        vipCodes.saveAll(generated);

        auditLog.save(AuditLog.builder()
                .playerUuid(adminUuid)
                .action("VIP_CODES_GENERATED")
                .detail(request.count() + "x kód (" + durationLabel(request.durationDays()) + ", +"
                        + request.coinsBonus() + " coins, +" + request.cratesBonus() + " crates)")
                .createdAt(now)
                .build());

        return generated.stream().map(c -> toResponse(c, Map.of())).toList();
    }

    @Transactional(readOnly = true)
    public List<VipCodeResponse> list(Boolean used) {
        List<VipCode> codes;
        if (used == null) {
            codes = vipCodes.findAllByOrderByCreatedAtDesc();
        } else if (used) {
            codes = vipCodes.findAllByUsedByIsNotNullOrderByCreatedAtDesc();
        } else {
            codes = vipCodes.findAllByUsedByIsNullOrderByCreatedAtDesc();
        }

        List<String> usedByUuids = codes.stream()
                .map(VipCode::getUsedBy)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<String, String> nickByUuid = players.findAllById(usedByUuids).stream()
                .collect(Collectors.toMap(Player::getUuid, Player::getNick));

        return codes.stream().map(c -> toResponse(c, nickByUuid)).toList();
    }

    @Transactional
    public void revoke(String adminUuid, String rawCode) {
        VipCode code = vipCodes.findByCode(rawCode.trim().toUpperCase())
                .orElseThrow(() -> ApiException.notFound("VIP kód neexistuje."));
        if (code.isUsed()) {
            throw ApiException.conflict("Použitý kód už nelze zneplatnit.");
        }
        vipCodes.delete(code);

        auditLog.save(AuditLog.builder()
                .playerUuid(adminUuid)
                .action("VIP_CODE_REVOKED")
                .detail(code.getCode())
                .createdAt(Instant.now())
                .build());
    }

    private String generateUniqueCode() {
        for (int attempt = 0; attempt < MAX_GENERATE_ATTEMPTS; attempt++) {
            String candidate = "QPLAY-" + randomSegment() + "-" + randomSegment();
            if (!vipCodes.existsById(candidate)) {
                return candidate;
            }
        }
        throw ApiException.conflict("Nepodařilo se vygenerovat unikátní kód, zkus to prosím znovu.");
    }

    private String randomSegment() {
        StringBuilder sb = new StringBuilder(SEGMENT_LENGTH);
        for (int i = 0; i < SEGMENT_LENGTH; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }

    private String durationLabel(Integer durationDays) {
        return durationDays == null ? "navždy" : durationDays + " dní";
    }

    private VipCodeResponse toResponse(VipCode c, Map<String, String> nickByUuid) {
        return VipCodeResponse.builder()
                .code(c.getCode())
                .durationDays(c.getDurationDays())
                .coinsBonus(c.getCoinsBonus())
                .cratesBonus(c.getCratesBonus())
                .createdBy(c.getCreatedBy())
                .createdAt(c.getCreatedAt())
                .used(c.isUsed())
                .usedBy(c.getUsedBy())
                .usedByNick(c.getUsedBy() == null ? null : nickByUuid.get(c.getUsedBy()))
                .usedAt(c.getUsedAt())
                .build();
    }
}
