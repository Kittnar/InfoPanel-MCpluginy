package cz.qplay.plugin.listener;

import cz.qplay.plugin.QPlayPlugin;
import cz.qplay.plugin.db.PlayerRepository;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Zajišťuje synchronizaci základních hráčských dat do MySQL při připojení a
 * odpojení - přesně ty sloupce, které web panel zobrazuje na obrazovce
 * "Domů" (poslední přihlášení, poslední IP, čas strávený na serveru...).
 */
public final class PlayerConnectionListener implements Listener {

    private final QPlayPlugin plugin;
    private final PlayerRepository repository;

    /** Čas připojení hráče (epoch millis) - pro dopočet doby hraní při odchodu. */
    private final Map<UUID, Long> joinedAt = new ConcurrentHashMap<>();

    public PlayerConnectionListener(QPlayPlugin plugin, PlayerRepository repository) {
        this.plugin = plugin;
        this.repository = repository;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        String ip = resolveIp(player);
        joinedAt.put(uuid, System.currentTimeMillis());

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () ->
                repository.upsertOnJoin(uuid, player.getName(), ip));
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        Long joinedMillis = joinedAt.remove(uuid);
        if (joinedMillis == null) {
            return;
        }
        long sessionSeconds = Math.max(0, (System.currentTimeMillis() - joinedMillis) / 1000);

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () ->
                repository.addPlaytimeSeconds(uuid, sessionSeconds));
    }

    private String resolveIp(Player player) {
        InetSocketAddress address = player.getAddress();
        return address == null || address.getAddress() == null
                ? null
                : address.getAddress().getHostAddress();
    }
}
