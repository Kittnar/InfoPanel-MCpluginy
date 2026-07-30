package cz.qplay.plugin.db;

import cz.qplay.plugin.model.BanInfo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Přístupová vrstva nad tabulkou {@code bans} - používá se jak pro vynucování
 * banů/mutů (přihlášení, chat), tak pro herní příkazy /ban, /mute, /lookup...
 * Stejnou tabulku spravuje i qplay-api (obrazovky "Blacklist" a "Unbany").
 */
public final class BanRepository {

    private static final Logger LOGGER = Logger.getLogger("QPlay");

    private final Database database;

    public BanRepository(Database database) {
        this.database = database;
    }

    /** Aktuálně aktivní (nezrušený a nevypršelý) záznam daného typu pro hráče, pokud existuje. */
    public Optional<BanInfo> findActive(UUID playerUuid, String type) {
        String sql = """
                SELECT id, player_uuid, type, reason, moderator_uuid, created_at, expires_at, revoked, revoke_reason
                FROM bans
                WHERE player_uuid = ? AND type = ? AND revoked = FALSE
                  AND (expires_at IS NULL OR expires_at > NOW())
                ORDER BY created_at DESC
                LIMIT 1
                """;
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, playerUuid.toString());
            ps.setString(2, type);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(map(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Nepodařilo se ověřit ban/mute hráče " + playerUuid, e);
            return Optional.empty();
        }
    }

    /** Posledních 25 záznamů (ban i mute) hráče, pro příkaz /lookup. */
    public List<BanInfo> history(UUID playerUuid) {
        String sql = """
                SELECT id, player_uuid, type, reason, moderator_uuid, created_at, expires_at, revoked, revoke_reason
                FROM bans
                WHERE player_uuid = ?
                ORDER BY created_at DESC
                LIMIT 25
                """;
        List<BanInfo> result = new ArrayList<>();
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, playerUuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Nepodařilo se načíst historii banů hráče " + playerUuid, e);
        }
        return result;
    }

    public void create(UUID playerUuid, String type, String reason, UUID moderatorUuid, Instant expiresAt) {
        String sql = """
                INSERT INTO bans (player_uuid, type, reason, moderator_uuid, created_at, expires_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, playerUuid.toString());
            ps.setString(2, type);
            ps.setString(3, reason);
            ps.setString(4, moderatorUuid.toString());
            ps.setTimestamp(5, Timestamp.from(Instant.now()));
            if (expiresAt == null) {
                ps.setNull(6, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(6, Timestamp.from(expiresAt));
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Nepodařilo se uložit " + type + " hráče " + playerUuid, e);
        }
    }

    /** Zruší všechny aktivní záznamy daného typu pro hráče. Vrací počet zrušených řádků. */
    public int revokeActive(UUID playerUuid, String type, UUID moderatorUuid, String revokeReason) {
        String sql = """
                UPDATE bans
                SET revoked = TRUE, revoked_by = ?, revoked_at = ?, revoke_reason = ?
                WHERE player_uuid = ? AND type = ? AND revoked = FALSE
                  AND (expires_at IS NULL OR expires_at > NOW())
                """;
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (moderatorUuid == null) {
                ps.setNull(1, Types.CHAR);
            } else {
                ps.setString(1, moderatorUuid.toString());
            }
            ps.setTimestamp(2, Timestamp.from(Instant.now()));
            ps.setString(3, revokeReason);
            ps.setString(4, playerUuid.toString());
            ps.setString(5, type);
            return ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Nepodařilo se zrušit " + type + " hráče " + playerUuid, e);
            return 0;
        }
    }

    private BanInfo map(ResultSet rs) throws SQLException {
        Timestamp expires = rs.getTimestamp("expires_at");
        return new BanInfo(
                rs.getLong("id"),
                UUID.fromString(rs.getString("player_uuid")),
                rs.getString("type"),
                rs.getString("reason"),
                UUID.fromString(rs.getString("moderator_uuid")),
                rs.getTimestamp("created_at").toInstant(),
                expires == null ? null : expires.toInstant(),
                rs.getBoolean("revoked"),
                rs.getString("revoke_reason")
        );
    }
}
