package cz.qplay.api.voucher;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Mapování na tabulku {@code gift_vouchers} (viz db/schema.sql). Hráč vloží
 * část vlastních coins/crates do poukázky a předá vygenerovaný kód jinému
 * hráči (mimo panel, např. na Discordu), který si ho pak sám uplatní.
 */
@Entity
@Table(name = "gift_vouchers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GiftVoucher {

    @Id
    @Column(name = "code", length = 32, nullable = false)
    private String code;

    @Column(name = "created_by", length = 36, nullable = false)
    private String createdBy;

    @Column(name = "coins_amount", nullable = false)
    private long coinsAmount;

    @Column(name = "crates_amount", nullable = false)
    private int cratesAmount;

    @Column(name = "message", length = 140)
    private String message;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "redeemed_by", length = 36)
    private String redeemedBy;

    @Column(name = "redeemed_at")
    private Instant redeemedAt;
}
