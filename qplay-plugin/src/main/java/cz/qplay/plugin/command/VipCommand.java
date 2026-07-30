package cz.qplay.plugin.command;

import cz.qplay.plugin.QPlayPlugin;
import cz.qplay.plugin.db.PlayerRepository;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * /vip [hráč]
 * /vip give &lt;hráč&gt; &lt;dny|navzdy&gt;
 *
 * Poznámka: aktivace pomocí VIP kódu z panelu (Aktivovat VIP kód) probíhá
 * přes qplay-api a zapisuje přímo do DB - tento příkaz je doplňkový
 * administrátorský nástroj přímo ve hře.
 */
public final class VipCommand extends AbstractQPlayCommand implements TabCompleter {

    private final PlayerRepository repository;

    public VipCommand(QPlayPlugin plugin, PlayerRepository repository) {
        super(plugin);
        this.repository = repository;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args.length == 1) {
            OfflinePlayer target = args.length == 1
                    ? Bukkit.getOfflinePlayer(args[0])
                    : (sender instanceof Player p ? p : null);
            if (target == null) {
                sendMessage(sender, "&cTento příkaz bez argumentu lze použít jen ve hře.");
                return true;
            }
            if (args.length == 1 && !sender.hasPermission("qplay.vip.others")
                    && !(sender instanceof Player p2 && p2.getUniqueId().equals(target.getUniqueId()))) {
                sendNoPermission(sender);
                return true;
            }
            showVipStatus(sender, target);
            return true;
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            if (!sender.hasPermission("qplay.vip.others")) {
                sendNoPermission(sender);
                return true;
            }
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
            Instant expiresAt;
            if (args[2].equalsIgnoreCase("navzdy") || args[2].equalsIgnoreCase("forever")) {
                expiresAt = null;
            } else {
                try {
                    long days = Long.parseLong(args[2]);
                    expiresAt = Instant.now().plus(days, ChronoUnit.DAYS);
                } catch (NumberFormatException e) {
                    sendMessage(sender, "&cPočet dní musí být číslo, nebo napiš 'navzdy'.");
                    return true;
                }
            }
            final Instant finalExpiresAt = expiresAt;
            plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () ->
                    repository.grantVip(target.getUniqueId(), finalExpiresAt));
            sendMessage(sender, "&aVIP uděleno hráči &e" + target.getName()
                    + "&a" + (expiresAt == null ? " &7(navždy)." : " &7(do " + expiresAt + ")."));
            return true;
        }

        sendMessage(sender, "&cPoužití: /vip [hráč] | /vip give <hráč> <dny|navzdy>");
        return true;
    }

    private void showVipStatus(CommandSender sender, OfflinePlayer target) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            var data = repository.find(target.getUniqueId());
            if (data.isEmpty()) {
                sendMessage(sender, "&cHráč '" + target.getName() + "' nebyl v databázi nalezen.");
                return;
            }
            boolean active = data.get().hasActiveVip();
            String expiry = data.get().vipExpiresAt() == null ? "navždy" : data.get().vipExpiresAt().toString();
            sendMessage(sender, "&7" + data.get().nick() + " VIP: " + (active ? "&aAno" : "&cNe")
                    + (active ? " &7(expirace: &e" + expiry + "&7)" : ""));
        });
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            List<String> options = onlinePlayerNames("");
            return filterStartsWith(concatGive(options), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            return onlinePlayerNames(args[1]);
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            return filterStartsWith(List.of("7", "30", "90", "365", "navzdy"), args[2]);
        }
        return List.of();
    }

    private List<String> concatGive(List<String> names) {
        var list = new java.util.ArrayList<String>();
        list.add("give");
        list.addAll(names);
        return list;
    }
}
