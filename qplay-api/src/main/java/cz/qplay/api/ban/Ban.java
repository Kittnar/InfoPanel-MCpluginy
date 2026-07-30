package cz.qplay.api.ban;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

/**
 * Mapování na tabulku {@code bans} (viz db/schema.sql). Slouží jak pro bany,
 * tak pro muty - rozlišuje je sloupec {@code type} (BAN | MUTE). Do stejné
 * tabulky nahlíží i qplay-plugin při přihlašování/odesílání zpráv hráče.
 */
@Entity
@Table(name = "bans")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ban {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "player_uuid", nullable = false, length = 36)
    private String playerUuid;

    @Column(name = "type", nullable = false, length = 16)
    private String type;

    @Column(name = "reason", nullable = false)
    private String reason;

    @Column(name = "moderator_uuid", nullable = false, length = 36)
    private String moderatorUuid;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "revoked", nullable = false)
    private boolean revoked;

    @Column(name = "revoked_by", length = 36)
    private String revokedBy;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "revoke_reason")
    private String revokeReason;

    public boolean isPermanent() {
        return expiresAt == null;
    }

    public boolean isActive() {
        if (revoked) {
            return false;
        }
        return expiresAt == null || expiresAt.isAfter(Instant.now());
    }
}
