package cz.kittnar.gadgets.gadget.impl;

import cz.kittnar.gadgets.KittnarGadgetsPlugin;
import cz.kittnar.gadgets.gadget.Gadget;
import cz.kittnar.gadgets.model.GadgetDefinition;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * "Perleťová bubblina" - po aktivaci hráče na 6 sekund obklopí stoupající
 * perleťové bubliny (skvěle vypadá při plavání/rybaření na hladině).
 */
public final class BubbleTrailGadget implements Gadget {

    private static final GadgetDefinition DEFINITION = new GadgetDefinition(
            "bubble_trail",
            "Perleťová bublina",
            "Na 6 sekund tě obklopí sloup perleťových bublinek.",
            Material.HEART_OF_THE_SEA,
            15
    );

    @Override
    public GadgetDefinition definition() {
        return DEFINITION;
    }

    @Override
    public void activate(Player player, KittnarGadgetsPlugin plugin) {
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_BUBBLE_COLUMN_UPWARDS_AMBIENT, 0.8f, 1.2f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || ticks >= 6 * 20) {
                    cancel();
                    return;
                }
                Location base = player.getLocation();
                player.getWorld().spawnParticle(Particle.BUBBLE_COLUMN_UP, base, 6, 0.35, 0.1, 0.35, 0.01);
                ticks += 5;
            }
        }.runTaskTimer(plugin, 0L, 5L);
    }
}
