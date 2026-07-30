package cz.qplay.plugin.command;

import cz.qplay.plugin.QPlayPlugin;
import cz.qplay.plugin.db.BanRepository;
import cz.qplay.plugin.db.PlayerRepository;
import cz.qplay.plugin.model.BanInfo;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** /lookup &lt;hráč&gt; - profil a historie banů/mutů rovnou ve hře. */
public final class LookupCommand extends AbstractQPlayCommand implements TabCompleter {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter
            .ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.systemDefault());

    private final PlayerRepository playerRepository;
    private final BanRepository banRepository;

    public LookupCommand(QPlayPlugin plugin, PlayerRepository playerRepository, BanRepository banRepository) {
        super(plugin);
        this.playerRepository = playerRepository;
        this.banRepository = banRepository;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            sendMessage(sender, "&cPoužití: /lookup <hráč>");
            return true;
        }
        String targetName = args[0];

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            Optional<UUID> uuidOpt = resolveTargetUuid(targetName);
            if (uuidOpt.isEmpty()) {
                sendMessage(sender, "&cHráč '" + targetName + "' nebyl v databázi nalezen.");
                return;
            }
            var dataOpt = playerRepository.find(uuidOpt.get());
            if (dataOpt.isEmpty()) {
                sendMessage(sender, "&cHráč '" + targetName + "' nebyl v databázi nalezen.");
                return;
            }
            var data = dataOpt.get();

            sendMessage(sender, "&8&m----&r &cLookup: &e" + data.nick() + " &8&m----");
            sendMessage(sender, "&7UUID: &f" + data.uuid());
            sendMessage(sender, "&7Skupina: &f" + data.groupName());
            sendMessage(sender, "&7VIP: " + (data.hasActiveVip() ? "&aAno" : "&cNe"));
            sendMessage(sender, "&7Coins: &f" + data.coins() + " &7| Crates: &f" + data.crates());
            sendMessage(sender, "&7Poslední IP: &f" + (data.lastIp() == null ? "---" : data.lastIp()));
            sendMessage(sender, "&7Poslední přihlášení: &f"
                    + (data.lastLogin() == null ? "---" : DATE_FORMAT.format(data.lastLogin())));

            List<BanInfo> history = banRepository.history(data.uuid());
            if (history.isEmpty()) {
                sendMessage(sender, "&7Bany/muty: &fžádný záznam");
                return;
            }
            sendMessage(sender, "&7Historie banů/mutů (posledních " + history.size() + "):");
            for (BanInfo ban : history) {
                String status = ban.revoked()
                        ? "&8[zrušeno]"
                        : ban.isActive()
                            ? (ban.isPermanent() ? "&c[aktivní navždy]" : "&e[aktivní do " + DATE_FORMAT.format(ban.expiresAt()) + "]")
                            : "&7[vypršel]";
                sendMessage(sender, "&7 - &f" + ban.type() + " " + status + " &7- " + ban.reason());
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
        return List.of();
    }
}
