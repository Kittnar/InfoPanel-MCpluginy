package cz.qplay.api.domain;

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
 * Mapování na tabulku {@code players} (viz db/schema.sql). Sdílená mezi
 * herním pluginem a tímto API - proto {@code updatable} pole odpovídají
 * pouze sloupcům, které smí měnit panel (přepínače, heslo, nick...), zatímco
 * herní statistiky (coins, crates, playtime) jsou primárně zapisovány pluginem.
 */
@Entity
@Table(name = "players")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Player {

    @Id
    @Column(name = "uuid", length = 36, nullable = false)
    private String uuid;

    @Column(name = "nick", length = 16, nullable = false)
    private String nick;

    @Column(name = "email")
    private String email;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "group_name", nullable = false)
    private String groupName;

    @Column(name = "vip_active", nullable = false)
    private boolean vipActive;

    @Column(name = "vip_expires_at")
    private Instant vipExpiresAt;

    @Column(name = "coins", nullable = false)
    private long coins;

    @Column(name = "crates", nullable = false)
    private int crates;

    @Column(name = "last_ip")
    private String lastIp;

    @Column(name = "first_login")
    private Instant firstLogin;

    @Column(name = "last_login")
    private Instant lastLogin;

    @Column(name = "playtime_seconds", nullable = false)
    private long playtimeSeconds;

    @Column(name = "allow_passwordless_login", nullable = false)
    private boolean allowPasswordlessLogin;

    @Column(name = "allow_foreign_country", nullable = false)
    private boolean allowForeignCountry;

    @Column(name = "allow_email_notifications", nullable = false)
    private boolean allowEmailNotifications;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    public boolean hasActiveVip() {
        if (!vipActive) {
            return false;
        }
        return vipExpiresAt == null || vipExpiresAt.isAfter(Instant.now());
    }
}
