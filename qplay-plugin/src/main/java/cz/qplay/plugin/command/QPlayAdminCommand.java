package cz.qplay.plugin.command;

import cz.qplay.plugin.QPlayPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;

/** /qplay reload */
public final class QPlayAdminCommand extends AbstractQPlayCommand {

    public QPlayAdminCommand(QPlayPlugin plugin) {
        super(plugin);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("qplay.admin")) {
            sendNoPermission(sender);
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reloadConfig();
            sendMessage(sender, "&aKonfigurace znovu načtena.");
            return true;
        }
        sendMessage(sender, "&cPoužití: /qplay reload");
        return true;
    }
}
