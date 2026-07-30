package cz.qplay.plugin.command;

import cz.qplay.plugin.QPlayPlugin;
import cz.qplay.plugin.db.BanRepository;
import cz.qplay.plugin.db.PlayerRepository;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * /ban &lt;hráč&gt; &lt;důvod...&gt;
 * /tempban &lt;hráč&gt; &lt;hodiny&gt; &lt;důvod...&gt;
 *
 * Jedna třída obsluhuje obě varianty (permanentní i dočasný ban), rozlišené
 * příznakem {@code temporary} nastaveným při registraci v {@code QPlayPlugin}.
 */
public final class BanCommand extends AbstractQPlayCommand implements TabCompleter {

    private final BanRepository banRepository;
    private final PlayerRepository playerRepository;
    private final boolean temporary;

    public BanCommand(QPlayPlugin plugin, BanRepository banRepository, PlayerRepository playerRepository, boolean temporary) {
        super(plugin);
        this.banRepository = banRepository;
        this.playerRepository = playerRepository;
        this.temporary = temporary;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        int minArgs = temporary ? 3 : 2;
        if (args.length < minArgs) {
            sendMessage(sender, temporary
                    ? "&cPoužití: /tempban <hráč> <hodiny> <důvod...>"
                    : "&cPoužití: /ban <hráč> <důvod...>");
            return true;
        }
        if (!(sender instanceof Player moderator)) {
            sendMessage(sender, "&cTento příkaz může použít jen hráč, ne konzole.");
            return true;
        }

        String targetName = args[0];
        Long hours = null;
        String reason;
        if (temporary) {
            Long parsed = parseLong(sender, args[1]);
            if (parsed == null) return true;
            hours = parsed;
            reason = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
        } else {
            reason = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        }

        UUID moderatorUuid = moderator.getUniqueId();
        Long finalHours = hours;

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            Optional<UUID> targetUuid = resolveTargetUuid(targetName);
            if (targetUuid.isEmpty()) {
                sendMessage(sender, "&cHráč '" + targetName + "' nebyl v databázi nalezen.");
                return;
            }

            Instant expiresAt = finalHours == null ? null : Instant.now().plus(finalHours, ChronoUnit.HOURS);
            banRepository.create(targetUuid.get(), "BAN", reason, moderatorUuid, expiresAt);

            sendMessage(sender, "&aHráč &e" + targetName + " &abyl zabanován. &7Důvod: &f" + reason
                    + (expiresAt == null ? " &7(navždy)" : " &7(do " + expiresAt + ")"));

            Player online = Bukkit.getPlayer(targetUuid.get());
            if (online != null) {
                String kickMessage = "&cByl jsi zabanován.\n&7Důvod: &f" + reason
                        + (expiresAt == null ? "\n&7Navždy" : "\n&7Do: &f" + expiresAt);
                plugin.getServer().getScheduler().runTask(plugin, () ->
                        online.kickPlayer(ChatColor.translateAlternateColorCodes('&', kickMessage)));
            }
        });
        return true;
    }

    private Optional<UUID> resolveTargetUuid(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return Optional.of(online.getUniqueId());
        }
        return playerRepository.findUuidByNick(name);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return onlinePlayerNames(args[0]);
        }
        if (temporary && args.length == 2) {
            return filterStartsWith(List.of("1", "6", "24", "72", "168"), args[1]);
        }
        return List.of();
    }
}
