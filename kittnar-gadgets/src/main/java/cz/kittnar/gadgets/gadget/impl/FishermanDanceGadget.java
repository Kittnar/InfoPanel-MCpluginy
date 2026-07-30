package cz.kittnar.gadgets.gadget.impl;

import cz.kittnar.gadgets.KittnarGadgetsPlugin;
import cz.kittnar.gadgets.gadget.Gadget;
import cz.kittnar.gadgets.model.GadgetDefinition;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/** "Rybářský tanec" - krátká emote animace z hudebních nota-částic + zvuk, čistě pro zábavu. */
public final class FishermanDanceGadget implements Gadget {

    private static final GadgetDefinition DEFINITION = new GadgetDefinition(
            "fisherman_dance",
            "Rybářský tanec",
            "Zatancuješ si tradiční rybářský tanec pro radost okolí.",
            Material.FISHING_ROD,
            25
    );

    @Override
    public GadgetDefinition definition() {
        return DEFINITION;
    }

    @Override
    public void activate(Player player, KittnarGadgetsPlugin plugin) {
        for (var viewer : player.getWorld().getPlayers()) {
            if (viewer.getLocation().distanceSquared(player.getLocation()) <= 30 * 30) {
                viewer.sendMessage(Component.text("♪ ", NamedTextColor.YELLOW)
                        .append(Component.text(player.getName() + " tančí rybářský tanec!", NamedTextColor.GRAY)));
            }
        }

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || ticks >= 3 * 20) {
                    cancel();
                    return;
                }
                player.getWorld().spawnParticle(Particle.NOTE, player.getLocation().add(0, 2.2, 0), 1, 0.3, 0.2, 0.3, 1);
                if (ticks % 20 == 0) {
                    player.getWorld().playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_XYLOPHONE, 0.8f, 1.2f);
                }
                ticks += 5;
            }
        }.runTaskTimer(plugin, 0L, 5L);
    }
}
