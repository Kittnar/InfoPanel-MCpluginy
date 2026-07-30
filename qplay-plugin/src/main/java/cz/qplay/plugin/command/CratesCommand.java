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
 * /crates [hráč]
 * /crates give &lt;hráč&gt; &lt;množství&gt;
 */
public final class CratesCommand extends AbstractQPlayCommand implements TabCompleter {

    private final EconomyService economy;

    public CratesCommand(QPlayPlugin plugin, EconomyService economy) {
        super(plugin);
        this.economy = economy;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player p)) {
                sendMessage(sender, "&cTento příkaz bez argumentu lze použít jen ve hře.");
                return true;
            }
            return showCrates(sender, p);
        }

        if (args.length == 1) {
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
            if (!sender.hasPermission("qplay.crates.others")
                    && !(sender instanceof Player p && p.getUniqueId().equals(target.getUniqueId()))) {
                sendNoPermission(sender);
                return true;
            }
            return showCrates(sender, target);
        }

        if (args.length == 3 && (args[0].equalsIgnoreCase("give") || args[0].equalsIgnoreCase("take"))) {
            if (!sender.hasPermission("qplay.crates.others")) {
                sendNoPermission(sender);
                return true;
            }
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
            Long amount = parseLong(sender, args[2]);
            if (amount == null) return true;

            boolean ok = args[0].equalsIgnoreCase("give")
                    ? economy.giveCrates(target.getUniqueId(), amount.intValue())
                    : economy.takeCrates(target.getUniqueId(), amount.intValue());

            sendMessage(sender, ok
                    ? "&aHotovo. Bedny upraveny hráči &e" + target.getName() + "&a."
                    : "&cOperace se nezdařila (hráč nemusí v DB existovat).");
            return true;
        }

        sendMessage(sender, "&cPoužití: /crates [hráč] | /crates give <hráč> <množství> | /crates take <hráč> <množství>");
        return true;
    }

    private boolean showCrates(CommandSender sender, OfflinePlayer target) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            var data = plugin.playerRepository().find(target.getUniqueId());
            if (data.isEmpty()) {
                sendMessage(sender, "&cHráč '" + target.getName() + "' nebyl v databázi nalezen.");
                return;
            }
            sendMessage(sender, "&7" + data.get().nick() + " má &e" + data.get().crates() + " &7beden.");
        });
        return true;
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
