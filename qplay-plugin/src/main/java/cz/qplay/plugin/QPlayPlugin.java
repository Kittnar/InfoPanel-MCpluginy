package cz.qplay.plugin;

import cz.qplay.plugin.command.BanCommand;
import cz.qplay.plugin.command.CoinsCommand;
import cz.qplay.plugin.command.CratesCommand;
import cz.qplay.plugin.command.LookupCommand;
import cz.qplay.plugin.command.MuteCommand;
import cz.qplay.plugin.command.QPlayAdminCommand;
import cz.qplay.plugin.command.TicketCommand;
import cz.qplay.plugin.command.UnbanCommand;
import cz.qplay.plugin.command.UnmuteCommand;
import cz.qplay.plugin.command.VipCommand;
import cz.qplay.plugin.db.BanRepository;
import cz.qplay.plugin.db.Database;
import cz.qplay.plugin.db.PlayerRepository;
import cz.qplay.plugin.db.TicketRepository;
import cz.qplay.plugin.economy.EconomyService;
import cz.qplay.plugin.listener.BanEnforcementListener;
import cz.qplay.plugin.listener.MuteEnforcementListener;
import cz.qplay.plugin.listener.PlayerConnectionListener;
import cz.qplay.plugin.task.PlaytimeSyncTask;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

/**
 * Hlavní třída pluginu QPlay.
 *
 * <p>Zodpovídá za:
 * <ul>
 *   <li>připojení do sdílené MySQL databáze (stejné schéma jako qplay-api),</li>
 *   <li>synchronizaci hráčských dat (coins, crates, VIP, playtime, poslední IP...) při
 *       příchodu/odchodu hráče,</li>
 *   <li>vlastní jednoduchou ekonomiku (coins/crates) ovládanou příkazy a budoucími
 *       herními moduly (crate-opening, minihry...),</li>
 *   <li>vystavení dat webovému panelu QPlay (qplay-web) přes API vrstvu (qplay-api),
 *       která čte/píše do stejné databáze.</li>
 * </ul>
 */
public final class QPlayPlugin extends JavaPlugin {

    private Database database;
    private PlayerRepository playerRepository;
    private EconomyService economyService;
    private BanRepository banRepository;
    private TicketRepository ticketRepository;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadConfig();

        if (!initDatabase()) {
            getLogger().severe("Nepodařilo se připojit k databázi - plugin se vypíná. " +
                    "Zkontroluj nastavení v config.yml (sekce 'database').");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        this.playerRepository = new PlayerRepository(database);
        this.economyService = new EconomyService(playerRepository, getConfig());
        this.banRepository = new BanRepository(database);
        this.ticketRepository = new TicketRepository(database);

        registerListeners();
        registerCommands();
        registerTasks();

        getLogger().info("QPlay plugin úspěšně nastartován (DB připojení OK).");
    }

    @Override
    public void onDisable() {
        if (database != null) {
            database.close();
        }
        getLogger().info("QPlay plugin vypnut, DB spojení uzavřeno.");
    }

    private boolean initDatabase() {
        FileConfiguration cfg = getConfig();
        try {
            this.database = new Database(
                    cfg.getString("database.host", "127.0.0.1"),
                    cfg.getInt("database.port", 3306),
                    cfg.getString("database.name", "qplay"),
                    cfg.getString("database.user", "qplay"),
                    cfg.getString("database.password", "qplay"),
                    cfg.getString("database.jdbc-params", ""),
                    cfg.getInt("database.pool-size", 10)
            );
            database.testConnection();
            return true;
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "Chyba při inicializaci databáze", e);
            return false;
        }
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(
                new PlayerConnectionListener(this, playerRepository), this);
        getServer().getPluginManager().registerEvents(
                new BanEnforcementListener(banRepository), this);
        getServer().getPluginManager().registerEvents(
                new MuteEnforcementListener(banRepository), this);
    }

    private void registerCommands() {
        var coins = new CoinsCommand(this, economyService);
        getCommand("coins").setExecutor(coins);
        getCommand("coins").setTabCompleter(coins);

        var crates = new CratesCommand(this, economyService);
        getCommand("crates").setExecutor(crates);
        getCommand("crates").setTabCompleter(crates);

        var vip = new VipCommand(this, playerRepository);
        getCommand("vip").setExecutor(vip);
        getCommand("vip").setTabCompleter(vip);

        getCommand("qplay").setExecutor(new QPlayAdminCommand(this));

        var ban = new BanCommand(this, banRepository, playerRepository, false);
        getCommand("ban").setExecutor(ban);
        getCommand("ban").setTabCompleter(ban);

        var tempban = new BanCommand(this, banRepository, playerRepository, true);
        getCommand("tempban").setExecutor(tempban);
        getCommand("tempban").setTabCompleter(tempban);

        var unban = new UnbanCommand(this, banRepository, playerRepository);
        getCommand("unban").setExecutor(unban);
        getCommand("unban").setTabCompleter(unban);

        var mute = new MuteCommand(this, banRepository, playerRepository, false);
        getCommand("mute").setExecutor(mute);
        getCommand("mute").setTabCompleter(mute);

        var tempmute = new MuteCommand(this, banRepository, playerRepository, true);
        getCommand("tempmute").setExecutor(tempmute);
        getCommand("tempmute").setTabCompleter(tempmute);

        var unmute = new UnmuteCommand(this, banRepository, playerRepository);
        getCommand("unmute").setExecutor(unmute);
        getCommand("unmute").setTabCompleter(unmute);

        var lookup = new LookupCommand(this, playerRepository, banRepository);
        getCommand("lookup").setExecutor(lookup);
        getCommand("lookup").setTabCompleter(lookup);

        getCommand("ticket").setExecutor(new TicketCommand(this, ticketRepository));
    }

    private void registerTasks() {
        long interval = getConfig().getLong("sync.playtime-flush-interval-ticks", 1200L);
        new PlaytimeSyncTask(this, playerRepository).runTaskTimer(this, interval, interval);
    }

    public PlayerRepository playerRepository() {
        return playerRepository;
    }

    public EconomyService economyService() {
        return economyService;
    }

    public BanRepository banRepository() {
        return banRepository;
    }

    public TicketRepository ticketRepository() {
        return ticketRepository;
    }
}
