package cz.qplay.plugin.command;

import cz.qplay.plugin.QPlayPlugin;
import cz.qplay.plugin.economy.EconomyService;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * /coins [hráč]
 * /coins give &lt;hráč&gt; &lt;množství&gt;
 * /coins take &lt;hráč&gt; &lt;množství&gt;
 */
public final class CoinsCommand extends AbstractQPlayCommand implements TabCompleter {

    private final EconomyService economy;

    public CoinsCommand(QPlayPlugin plugin, EconomyService economy) {
        super(plugin);
        this.economy = economy;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return showBalance(sender, sender instanceof Player p ? p : null);
        }

        if (args.length == 1) {
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
            if (!sender.hasPermission("qplay.coins.others") && !isSelf(sender, target)) {
                sendNoPermission(sender);
                return true;
            }
            return showBalance(sender, target);
        }

        if (args.length == 3 && (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("take"))) {
            if (!sender.hasPermission("qplay.coins.others")) {
                sendNoPermission(sender);
                return true;
            }
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
            Long amount = parseLong(sender, args[2]);
            if (amount == null) return true;

            boolean ok = args[0].equalsIgnoreCase("give")
                    ? economy.giveCoins(target.getUniqueId(), amount)
                    : economy.takeCoins(target.getUniqueId(), amount);

            sendMessage(sender, ok
                    ? "&aHotovo. " + (args[0].equalsIgnoreCase("give") ? "Přidáno" : "Odebráno")
                        + " &e" + amount + " &acoinů hráči &e" + target.getName() + "&a."
                    : "&cOperace se nezdařila (hráč nemusí v DB existovat).");
            return true;
        }

        sendMessage(sender, "&cPoužití: /coins [hráč] | /coins give <hráč> <množství> | /coins take <hráč> <množství>");
        return true;
    }

    private boolean showBalance(CommandSender sender, OfflinePlayer target) {
        if (target == null) {
            sendMessage(sender, "&cTento příkaz bez argumentu lze použít jen ve hře.");
            return true;
        }
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            var data = plugin.playerRepository().find(target.getUniqueId());
            if (data.isEmpty()) {
                sendMessage(sender, "&cHráč '" + target.getName() + "' nebyl v databázi nalezen.");
                return;
            }
            sendMessage(sender, "&7" + data.get().nick() + " má &e" + data.get().coins() + " &7coinů.");
        });
        return true;
    }

    private boolean isSelf(CommandSender sender, OfflinePlayer target) {
        return sender instanceof Player p && p.getUniqueId().equals(target.getUniqueId());
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filterStartsWith(List.of("give", "take"), args[0]);
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("take"))) {
            return onlinePlayerNames(args[1]);
        }
        return List.of();
    }
}
