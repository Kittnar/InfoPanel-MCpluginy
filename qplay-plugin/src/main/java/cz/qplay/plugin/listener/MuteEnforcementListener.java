package cz.qplay.plugin.listener;

import cz.qplay.plugin.db.BanRepository;
import cz.qplay.plugin.model.BanInfo;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Zabrání odeslání chatové zprávy hráči, který má aktivní mute (tabulka
 * {@code bans}, typ MUTE). Používá moderní Adventure-based chat event z
 * Paperu - {@link AsyncChatEvent} je vždy zpracován asynchronně, takže
 * synchronní JDBC dotaz zde neblokuje hlavní server thread.
 */
public final class MuteEnforcementListener implements Listener {

    private static final DateTimeFormatter EXPIRY_FORMAT = DateTimeFormatter
            .ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault());

    private final BanRepository banRepository;

    public MuteEnforcementListener(BanRepository banRepository) {
        this.banRepository = banRepository;
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        Optional<BanInfo> mute = banRepository.findActive(player.getUniqueId(), "MUTE");
        if (mute.isEmpty()) {
            return;
        }
        event.setCancelled(true);
        player.sendMessage(ChatColor.translateAlternateColorCodes('&', muteMessage(mute.get())));
    }

    private String muteMessage(BanInfo mute) {
        String durationPart = mute.isPermanent()
                ? "&7(navždy)"
                : "&7(do &f" + EXPIRY_FORMAT.format(mute.expiresAt()) + "&7)";
        return "&cJsi umlčen, nemůžeš psát do chatu. &7Důvod: &f" + mute.reason() + " " + durationPart;
    }
}
