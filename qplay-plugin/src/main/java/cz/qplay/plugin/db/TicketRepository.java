package cz.qplay.plugin.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Přístupová vrstva nad tabulkami {@code tickets} a {@code ticket_messages} -
 * umožňuje hráči založit ticket přímo ze hry příkazem /ticket, aniž by musel
 * jít do webového panelu.
 */
public final class TicketRepository {

    private static final Logger LOGGER = Logger.getLogger("QPlay");

    private final Database database;

    public TicketRepository(Database database) {
        this.database = database;
    }

    /** Založí nový ticket i s jeho první zprávou - obě vložení proběhnou v jedné transakci. */
    public boolean create(UUID playerUuid, String subject, String category, String message) {
        String insertTicket = """
                INSERT INTO tickets (player_uuid, subject, category, status, created_at, updated_at)
                VALUES (?, ?, ?, 'OPEN', ?, ?)
                """;
        String insertMessage = """
                INSERT INTO ticket_messages (ticket_id, author_uuid, is_staff, message, created_at)
                VALUES (?, ?, FALSE, ?, ?)
                """;
        Instant now = Instant.now();
        try (Connection c = database.getConnection()) {
            c.setAutoCommit(false);
            try {
                long ticketId;
                try (PreparedStatement ps = c.prepareStatement(insertTicket, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, playerUuid.toString());
                    ps.setString(2, subject);
                    ps.setString(3, category);
                    ps.setTimestamp(4, Timestamp.from(now));
                    ps.setTimestamp(5, Timestamp.from(now));
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            c.rollback();
                            return false;
                        }
                        ticketId = keys.getLong(1);
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(insertMessage)) {
                    ps.setLong(1, ticketId);
                    ps.setString(2, playerUuid.toString());
                    ps.setString(3, message);
                    ps.setTimestamp(4, Timestamp.from(now));
                    ps.executeUpdate();
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Nepodařilo se založit ticket pro " + playerUuid, e);
            return false;
        }
    }
}
