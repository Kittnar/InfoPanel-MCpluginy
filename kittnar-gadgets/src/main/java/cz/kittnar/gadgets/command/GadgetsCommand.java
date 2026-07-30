package cz.kittnar.gadgets.command;

import cz.kittnar.gadgets.GadgetManager;
import cz.kittnar.gadgets.KittnarGadgetsPlugin;
import cz.kittnar.gadgets.gui.GadgetMenuGui;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.stream.Collectors;

/** /gadgets - otevře menu; /gadgets equip &lt;id&gt;; /gadgets unequip */
public final class GadgetsCommand implements CommandExecutor, TabCompleter {

    private final KittnarGadgetsPlugin plugin;
    private final GadgetManager manager;

    public GadgetsCommand(KittnarGadgetsPlugin plugin, GadgetManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Tento příkaz lze použít jen ve hře.");
            return true;
        }

        if (args.length == 0) {
            player.openInventory(GadgetMenuGui.build(player, manager));
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("unequip")) {
            manager.unequip(player);
            player.sendMessage(ChatColor.GRAY + "Gadget odebrán.");
            return true;
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("equip")) {
            String error = manager.equip(player, args[1]);
            player.sendMessage(error != null ? error : ChatColor.GREEN + "Gadget vybaven!");
            return true;
        }

        player.sendMessage(ChatColor.RED + "Použití: /gadgets | /gadgets equip <id> | /gadgets unequip");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("equip", "unequip").stream()
                    .filter(s -> s.startsWith(args[0].toLowerCase()))
                    .collect(Collectors.toList());
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("equip")) {
            return manager.registry().allDefinitions().stream()
                    .map(d -> d.id())
                    .filter(id -> id.startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return List.of();
    }
}
