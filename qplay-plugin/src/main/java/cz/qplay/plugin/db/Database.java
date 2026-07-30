package cz.qplay.plugin.db;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Tenká obálka nad HikariCP connection poolem.
 *
 * <p>Databázové schéma je definováno v {@code db/schema.sql} v kořeni monorepa
 * a je sdílené s qplay-api - plugin do něj pouze zapisuje průběžná herní data
 * (poslední přihlášení, coins, crates, playtime...), zatímco panelové akce
 * (změna hesla, přepínače, VIP kódy) primárně obsluhuje qplay-api.
 */
public final class Database {

    private final HikariDataSource dataSource;

    public Database(String host, int port, String name, String user, String password,
                     String jdbcParams, int poolSize) {
        HikariConfig config = new HikariConfig();
        String params = (jdbcParams == null || jdbcParams.isBlank()) ? "" : "?" + jdbcParams;
        config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + name + params);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(Math.max(2, poolSize));
        config.setPoolName("QPlay-HikariPool");
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        this.dataSource = new HikariDataSource(config);
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public void testConnection() throws SQLException {
        try (Connection ignored = getConnection()) {
            // pouze ověření, že se lze připojit; výjimka se propaguje výše
        }
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }
}
