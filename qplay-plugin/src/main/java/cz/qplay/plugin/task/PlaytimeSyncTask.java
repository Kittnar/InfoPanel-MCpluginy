package cz.qplay.plugin.task;

import cz.qplay.plugin.QPlayPlugin;
import cz.qplay.plugin.db.PlayerRepository;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Pravidelně (viz {@code config.yml: sync.playtime-flush-interval-ticks}) připíše
 * do DB odehraný čas hráčů, kteří jsou stále online - jinak by se playtime v panelu
 * aktualizoval až při odpojení, což je nepříjemné u dlouhých session.
 */
public final class PlaytimeSyncTask extends BukkitRunnable {

    private final QPlayPlugin plugin;
    private final PlayerRepository repository;
    private final long intervalTicks;

    public PlaytimeSyncTask(QPlayPlugin plugin, PlayerRepository repository) {
        this.plugin = plugin;
        this.repository = repository;
        this.intervalTicks = plugin.getConfig().getLong("sync.playtime-flush-interval-ticks", 1200L);
    }

    @Override
    public void run() {
        long intervalSeconds = intervalTicks / 20L;
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            var uuid = player.getUniqueId();
            plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () ->
                    repository.addPlaytimeSeconds(uuid, intervalSeconds));
        }
    }
}
