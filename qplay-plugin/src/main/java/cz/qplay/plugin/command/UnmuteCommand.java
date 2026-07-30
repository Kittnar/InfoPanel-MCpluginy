package cz.qplay.plugin.command;

import cz.qplay.plugin.QPlayPlugin;
import cz.qplay.plugin.db.BanRepository;
import cz.qplay.plugin.db.PlayerRepository;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** /unmute &lt;hráč&gt; &lt;důvod...&gt; */
public final class UnmuteCommand extends AbstractQPlayCommand implements TabCompleter {

    private final BanRepository banRepository;
    private final PlayerRepository playerRepository;

    public UnmuteCommand(QPlayPlugin plugin, BanRepository banRepository, PlayerRepository playerRepository) {
        super(plugin);
        this.banRepository = banRepository;
        this.playerRepository = playerRepository;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 2) {
            sendMessage(sender, "&cPoužití: /unmute <hráč> <důvod...>");
            return true;
        }

        String targetName = args[0];
        String reason = String.join(" ", Arrays.copyOfRange(args, 1, args.length));
        UUID moderatorUuid = sender instanceof Player p ? p.getUniqueId() : null;

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            Optional<UUID> targetUuid = resolveTargetUuid(targetName);
            if (targetUuid.isEmpty()) {
                sendMessage(sender, "&cHráč '" + targetName + "' nebyl v databázi nalezen.");
                return;
            }
            int revoked = banRepository.revokeActive(targetUuid.get(), "MUTE", moderatorUuid, reason);
            sendMessage(sender, revoked > 0
                    ? "&aHráči &e" + targetName + " &abyl zrušen mute."
                    : "&cHráč &e" + targetName + " &cnemá žádný aktivní mute.");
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
        return List.of();
    }
}
