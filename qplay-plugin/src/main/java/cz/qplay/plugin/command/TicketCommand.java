package cz.qplay.plugin.command;

import cz.qplay.plugin.QPlayPlugin;
import cz.qplay.plugin.db.TicketRepository;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * /ticket &lt;zpráva...&gt; - založí ticket rovnou ze hry (kategorie "HRA",
 * předmět se automaticky odvodí z prvních ~40 znaků zprávy). Hráč pak stav
 * ticketu dál sleduje ve webovém panelu.
 */
public final class TicketCommand extends AbstractQPlayCommand {

    private static final int SUBJECT_MAX_LENGTH = 40;

    private final TicketRepository ticketRepository;

    public TicketCommand(QPlayPlugin plugin, TicketRepository ticketRepository) {
        super(plugin);
        this.ticketRepository = ticketRepository;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sendMessage(sender, "&cTento příkaz může použít jen hráč.");
            return true;
        }
        if (args.length == 0) {
            sendMessage(sender, "&cPoužití: /ticket <zpráva>");
            return true;
        }

        String message = String.join(" ", args);
        String subject = message.length() > SUBJECT_MAX_LENGTH
                ? message.substring(0, SUBJECT_MAX_LENGTH) + "…"
                : message;

        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            boolean ok = ticketRepository.create(player.getUniqueId(), subject, "HRA", message);
            sendMessage(sender, ok
                    ? "&aTicket byl založen, tým se ti brzy ozve. Stav můžeš sledovat i ve webovém panelu."
                    : "&cTicket se nepodařilo založit, zkus to prosím znovu.");
        });
        return true;
    }
}
