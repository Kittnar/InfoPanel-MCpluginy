package cz.qplay.plugin.listener;

import cz.qplay.plugin.db.BanRepository;
import cz.qplay.plugin.model.BanInfo;
import org.bukkit.ChatColor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Odmítne přihlášení hráče, který má v tabulce {@code bans} aktivní
 * (nezrušený a nevypršelý) záznam typu BAN. Event se zpracovává mimo hlavní
 * server thread, takže synchronní JDBC dotaz zde neblokuje herní smyčku.
 */
public final class BanEnforcementListener implements Listener {

    private static final DateTimeFormatter EXPIRY_FORMAT = DateTimeFormatter
            .ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault());

    private final BanRepository banRepository;

    public BanEnforcementListener(BanRepository banRepository) {
        this.banRepository = banRepository;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        Optional<BanInfo> ban = banRepository.findActive(event.getUniqueId(), "BAN");
        if (ban.isEmpty()) {
            return;
        }
        event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_BANNED,
                ChatColor.translateAlternateColorCodes('&', kickMessage(ban.get())));
    }

    private String kickMessage(BanInfo ban) {
        StringBuilder sb = new StringBuilder();
        sb.append("&cByl jsi zabanován ze serveru.\n");
        sb.append("&7Důvod: &f").append(ban.reason()).append("\n");
        if (ban.isPermanent()) {
            sb.append("&7Trvání: &fnavždy");
        } else {
            sb.append("&7Ban vyprší: &f").append(EXPIRY_FORMAT.format(ban.expiresAt()));
        }
        return sb.toString();
    }
}
