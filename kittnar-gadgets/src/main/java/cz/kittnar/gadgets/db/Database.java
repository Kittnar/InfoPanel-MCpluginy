package cz.kittnar.gadgets.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Úložná vrstva - SQLite (výchozí, zero-config, soubor {@code data.db} ve
 * složce pluginu) nebo MySQL podle {@code config.yml: storage.type}.
 */
public final class Database {

    private final HikariDataSource dataSource;
    private final boolean sqlite;

    public Database(FileConfiguration config, File dataFolder) {
        this.sqlite = !"mysql".equalsIgnoreCase(config.getString("storage.type", "sqlite"));

        HikariConfig hikari = new HikariConfig();
        if (sqlite) {
            File dbFile = new File(dataFolder, "data.db");
            hikari.setJdbcUrl("jdbc:sqlite:" + dbFile.getAbsolutePath());
            hikari.setMaximumPoolSize(1); // SQLite nepodporuje souběžné zápisy z více spojení
        } else {
            String host = config.getString("storage.mysql.host", "127.0.0.1");
            int port = config.getInt("storage.mysql.port", 3306);
            String name = config.getString("storage.mysql.name", "kittnar");
            hikari.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + name
                    + "?useSSL=false&serverTimezone=UTC&characterEncoding=utf8");
            hikari.setUsername(config.getString("storage.mysql.user", "kittnar"));
            hikari.setPassword(config.getString("storage.mysql.password", "kittnar"));
            hikari.setMaximumPoolSize(10);
        }
        hikari.setPoolName("Kittnar-HikariPool");
        this.dataSource = new HikariDataSource(hikari);

        createSchema();
    }

    private void createSchema() {
        String autoIncrement = sqlite ? "INTEGER PRIMARY KEY AUTOINCREMENT" : "BIGINT AUTO_INCREMENT PRIMARY KEY";

        String ownedTable = """
                CREATE TABLE IF NOT EXISTS kittnar_owned_gadgets (
                    id %s,
                    player_uuid VARCHAR(36) NOT NULL,
                    gadget_id VARCHAR(64) NOT NULL,
                    unlocked_at BIGINT NOT NULL,
                    UNIQUE(player_uuid, gadget_id)
                )
                """.formatted(autoIncrement);

        String equippedTable = """
                CREATE TABLE IF NOT EXISTS kittnar_equipped_gadget (
                    player_uuid VARCHAR(36) PRIMARY KEY,
                    gadget_id VARCHAR(64) NOT NULL
                )
                """;

        try (Connection c = getConnection(); Statement st = c.createStatement()) {
            st.execute(ownedTable);
            st.execute(equippedTable);
        } catch (SQLException e) {
            throw new IllegalStateException("Nepodařilo se vytvořit databázové schéma Kittnar Gadgets", e);
        }
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}
