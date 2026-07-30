package cz.qplay.plugin.command;

import cz.qplay.plugin.QPlayPlugin;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Společné pomocné metody pro herní příkazy QPlay (barevné zprávy pomocí
 * legacy '&amp;' kódů, tab-completion nápovědy, bezpečné parsování čísel).
 */
abstract class AbstractQPlayCommand implements CommandExecutor {

    protected final QPlayPlugin plugin;

    protected AbstractQPlayCommand(QPlayPlugin plugin) {
        this.plugin = plugin;
    }

    protected void sendMessage(CommandSender sender, String message) {
        String prefix = plugin.getConfig().getString("messages.prefix", "&8[&cQPlay&8] &7");
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', prefix + message));
    }

    protected void sendNoPermission(CommandSender sender) {
        sendMessage(sender, plugin.getConfig().getString("messages.no-permission", "&cNa tento příkaz nemáš oprávnění."));
    }

    protected Long parseLong(CommandSender sender, String raw) {
        try {
            long value = Long.parseLong(raw);
            if (value <= 0) {
                sendMessage(sender, plugin.getConfig().getString("messages.invalid-amount", "&cNeplatné množství."));
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            sendMessage(sender, plugin.getConfig().getString("messages.invalid-amount", "&cNeplatné množství."));
            return null;
        }
    }

    protected List<String> onlinePlayerNames(String prefix) {
        return filterStartsWith(
                Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList()),
                prefix);
    }

    protected List<String> filterStartsWith(List<String> options, String prefix) {
        String lower = prefix.toLowerCase();
        return options.stream()
                .filter(o -> o.toLowerCase().startsWith(lower))
                .collect(Collectors.toList());
    }
}
