package cz.kittnar.gadgets.command;

import cz.kittnar.gadgets.GadgetManager;
import cz.kittnar.gadgets.KittnarGadgetsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;
import java.util.stream.Collectors;

/** /kittnar unlock &lt;hráč&gt; &lt;gadget&gt; | /kittnar reload */
public final class KittnarAdminCommand implements CommandExecutor, TabCompleter {

    private final KittnarGadgetsPlugin plugin;
    private final GadgetManager manager;

    public KittnarAdminCommand(KittnarGadgetsPlugin plugin, GadgetManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("kittnar.admin")) {
            sender.sendMessage(ChatColor.RED + "Na tento příkaz nemáš oprávnění.");
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            sender.sendMessage(ChatColor.GREEN + "Konfigurace znovu načtena.");
            return true;
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("unlock")) {
            OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
            boolean unlocked = manager.unlock(target.getUniqueId(), args[2]);
            sender.sendMessage(unlocked
                    ? ChatColor.GREEN + "Gadget '" + args[2] + "' odemčen hráči " + args[1] + "."
                    : ChatColor.RED + "Nepodařilo se odemknout (neplatné ID gadgetu, nebo už ho hráč vlastní).");
            return true;
        }

        sender.sendMessage(ChatColor.RED + "Použití: /kittnar unlock <hráč> <gadget> | /kittnar reload");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("unlock", "reload").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("unlock")) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(p -> p.getName())
                    .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("unlock")) {
            return manager.registry().allDefinitions().stream()
                    .map(d -> d.id())
                    .filter(id -> id.startsWith(args[2].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return List.of();
    }
}
