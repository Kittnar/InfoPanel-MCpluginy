package cz.kittnar.gadgets.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class GadgetRepository {

    private static final Logger LOGGER = Logger.getLogger("KittnarGadgets");

    private final Database database;

    public GadgetRepository(Database database) {
        this.database = database;
    }

    public Set<String> ownedGadgets(UUID player) {
        Set<String> result = new LinkedHashSet<>();
        String sql = "SELECT gadget_id FROM kittnar_owned_gadgets WHERE player_uuid = ?";
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, player.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(rs.getString("gadget_id"));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Nepodařilo se načíst vlastněné gadgety pro " + player, e);
        }
        return result;
    }

    public boolean owns(UUID player, String gadgetId) {
        String sql = "SELECT 1 FROM kittnar_owned_gadgets WHERE player_uuid = ? AND gadget_id = ?";
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, player.toString());
            ps.setString(2, gadgetId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Nepodařilo se ověřit vlastnictví gadgetu", e);
            return false;
        }
    }

    public boolean unlock(UUID player, String gadgetId) {
        String sql = "INSERT INTO kittnar_owned_gadgets (player_uuid, gadget_id, unlocked_at) VALUES (?, ?, ?)";
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, player.toString());
            ps.setString(2, gadgetId);
            ps.setLong(3, Instant.now().getEpochSecond());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            // nejčastěji UNIQUE constraint (gadget už odemčen) - není to chyba hodná logu na WARNING úrovni
            return false;
        }
    }

    public Optional<String> equippedGadget(UUID player) {
        String sql = "SELECT gadget_id FROM kittnar_equipped_gadget WHERE player_uuid = ?";
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, player.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getString("gadget_id")) : Optional.empty();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Nepodařilo se načíst vybavený gadget", e);
            return Optional.empty();
        }
    }

    public void setEquippedGadget(UUID player, String gadgetId) {
        String sql = """
                INSERT INTO kittnar_equipped_gadget (player_uuid, gadget_id) VALUES (?, ?)
                ON CONFLICT(player_uuid) DO UPDATE SET gadget_id = excluded.gadget_id
                """;
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, player.toString());
            ps.setString(2, gadgetId);
            ps.executeUpdate();
        } catch (SQLException e) {
            // MySQL nepodporuje "ON CONFLICT" syntax -> fallback přes DELETE+INSERT
            upsertEquippedFallback(player, gadgetId);
        }
    }

    private void upsertEquippedFallback(UUID player, String gadgetId) {
        String delete = "DELETE FROM kittnar_equipped_gadget WHERE player_uuid = ?";
        String insert = "INSERT INTO kittnar_equipped_gadget (player_uuid, gadget_id) VALUES (?, ?)";
        try (Connection c = database.getConnection()) {
            try (PreparedStatement del = c.prepareStatement(delete)) {
                del.setString(1, player.toString());
                del.executeUpdate();
            }
            try (PreparedStatement ins = c.prepareStatement(insert)) {
                ins.setString(1, player.toString());
                ins.setString(2, gadgetId);
                ins.executeUpdate();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Nepodařilo se uložit vybavený gadget (fallback)", e);
        }
    }

    public void clearEquippedGadget(UUID player) {
        String sql = "DELETE FROM kittnar_equipped_gadget WHERE player_uuid = ?";
        try (Connection c = database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, player.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Nepodařilo se zrušit vybavený gadget", e);
        }
    }
}
