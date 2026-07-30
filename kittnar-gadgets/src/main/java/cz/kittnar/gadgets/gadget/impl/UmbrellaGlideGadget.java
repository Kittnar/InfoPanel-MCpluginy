package cz.kittnar.gadgets.gadget.impl;

import cz.kittnar.gadgets.KittnarGadgetsPlugin;
import cz.kittnar.gadgets.gadget.Gadget;
import cz.kittnar.gadgets.model.GadgetDefinition;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * "Rybářský deštník" - originální gadget inspirovaný rybářským tématem:
 * po aktivaci se hráči na pár sekund otevře neviditelný deštník (efekt
 * pomalého pádu + vizuální kruh částic nad hlavou), takže může efektně
 * seskočit z lodi/mola bez pádového poškození.
 */
public final class UmbrellaGlideGadget implements Gadget {

    private static final GadgetDefinition DEFINITION = new GadgetDefinition(
            "umbrella_glide",
            "Rybářský deštník",
            "Otevře kouzelný deštník a na 8 sekund tě nechá elegantně plachtit k zemi.",
            Material.NAUTILUS_SHELL,
            20
    );

    @Override
    public GadgetDefinition definition() {
        return DEFINITION;
    }

    @Override
    public void activate(Player player, KittnarGadgetsPlugin plugin) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, 8 * 20, 0, true, true));
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_ELYTRA_FLYING, 0.6f, 1.4f);

        Location loc = player.getLocation().add(0, 2.2, 0);
        double radius = 0.9;
        for (int i = 0; i < 24; i++) {
            double angle = (Math.PI * 2 * i) / 24;
            Location point = loc.clone().add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius);
            player.getWorld().spawnParticle(Particle.CLOUD, point, 1, 0, 0, 0, 0);
        }
    }
}
