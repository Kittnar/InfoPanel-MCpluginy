package cz.qplay.plugin.db;

import cz.qplay.plugin.model.PlayerData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Přístupová vrstva nad tabulkou {@code players}.
 *
 * <p>Všechny metody jsou synchronní JDBC volání - volající (listenery, příkazy,
 * naplánované úlohy) je musí spouštět mimo hlavní server thread
 * (viz {@link org.bukkit.scheduler.BukkitScheduler#runTaskAsynchronously}),
 * jinak dojde k blokaci herní smyčky.
 */
public final class PlayerRepository {

    private static final Logger LOGGER = Logger.getLogger("QPlay");

    private final Database database;

    public PlayerRepository(Database database) {
        this.database = database;
    }

    public Optional<PlayerData> find(UUID uuid) {
        String sql = """
                SELECT uuid, nick, email, group_name, vip_active, vip_expires_at, coins, crates,
                       last_ip, first_login, last_login, playtime_seconds,
                       allow_passwordless_login, allow_foreign_country, allow_email_notifications
                FROM players WHERE uuid = ?
                """;
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(map(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Nepodařilo se načíst hráče " + uuid, e);
            return Optional.empty();
        }
    }

    /**
     * Vytvoří hráče, pokud v DB ještě neexistuje, jinak aktualizuje nick, poslední
     * přihlášení a IP. Voláno z {@code PlayerConnectionListener} při připojení.
     */
    public void upsertOnJoin(UUID uuid, String nick, String ip) {
        String sql = """
                INSERT INTO players (uuid, nick, last_ip, first_login, last_login)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    nick = VALUES(nick),
                    last_ip = VALUES(last_ip),
                    last_login = VALUES(last_login)
                """;
        Instant now = Instant.now();
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ps.setString(2, nick);
            ps.setString(3, ip);
            ps.setTimestamp(4, Timestamp.from(now));
            ps.setTimestamp(5, Timestamp.from(now));
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Nepodařilo se uložit hráče při připojení: " + nick, e);
        }
    }

    public void addPlaytimeSeconds(UUID uuid, long seconds) {
        String sql = "UPDATE players SET playtime_seconds = playtime_seconds + ? WHERE uuid = ?";
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, seconds);
            ps.setString(2, uuid.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Nepodařilo se aktualizovat playtime pro " + uuid, e);
        }
    }

    public boolean addCoins(UUID uuid, long delta) {
        return addToBalance("coins", uuid, delta);
    }

    public boolean addCrates(UUID uuid, int delta) {
        return addToBalance("crates", uuid, delta);
    }

    private boolean addToBalance(String column, UUID uuid, long delta) {
        // column je pevně "coins" nebo "crates" (interní volání), ne uživatelský vstup -> bezpečné zřetězení
        String sql = "UPDATE players SET " + column + " = GREATEST(0, " + column + " + ?) WHERE uuid = ?";
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, delta);
            ps.setString(2, uuid.toString());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Nepodařilo se upravit " + column + " pro " + uuid, e);
            return false;
        }
    }

    public void grantVip(UUID uuid, Instant expiresAt) {
        String sql = "UPDATE players SET vip_active = TRUE, vip_expires_at = ? WHERE uuid = ?";
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (expiresAt == null) {
                ps.setNull(1, java.sql.Types.TIMESTAMP);
            } else {
                ps.setTimestamp(1, Timestamp.from(expiresAt));
            }
            ps.setString(2, uuid.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Nepodařilo se udělit VIP hráči " + uuid, e);
        }
    }

    /** Vyhledá hráče podle nicku (case-insensitive) - používá se v příkazech pro cílení offline hráčů. */
    public Optional<UUID> findUuidByNick(String nick) {
        String sql = "SELECT uuid FROM players WHERE nick = ? LIMIT 1";
        try (Connection c = database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nick);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(UUID.fromString(rs.getString("uuid")));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Nepodařilo se dohledat UUID pro nick " + nick, e);
            return Optional.empty();
        }
    }

    private PlayerData map(ResultSet rs) throws SQLException {
        Timestamp vipExp = rs.getTimestamp("vip_expires_at");
        Timestamp firstLogin = rs.getTimestamp("first_login");
        Timestamp lastLogin = rs.getTimestamp("last_login");
        return new PlayerData(
                UUID.fromString(rs.getString("uuid")),
                rs.getString("nick"),
                rs.getString("email"),
                rs.getString("group_name"),
                rs.getBoolean("vip_active"),
                vipExp == null ? null : vipExp.toInstant(),
                rs.getLong("coins"),
                rs.getInt("crates"),
                rs.getString("last_ip"),
                firstLogin == null ? null : firstLogin.toInstant(),
                lastLogin == null ? null : lastLogin.toInstant(),
                rs.getLong("playtime_seconds"),
                rs.getBoolean("allow_passwordless_login"),
                rs.getBoolean("allow_foreign_country"),
                rs.getBoolean("allow_email_notifications")
        );
    }
}
