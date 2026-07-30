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

/** "Svítící návnada" - hráč na 10 sekund viditelně září jako kouzelná rybářská návnada. */
public final class GlowingLureGadget implements Gadget {

    private static final GadgetDefinition DEFINITION = new GadgetDefinition(
            "glowing_lure",
            "Svítící návnada",
            "Na 10 sekund tě obalí magická záře kouzelné návnady.",
            Material.GLOW_INK_SAC,
            20
    );

    @Override
    public GadgetDefinition definition() {
        return DEFINITION;
    }

    @Override
    public void activate(Player player, KittnarGadgetsPlugin plugin) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.GLOWING, 10 * 20, 0, true, false));
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_GLOW_ITEM_FRAME_PLACE, 0.8f, 1.4f);

        Location loc = player.getLocation().add(0, 1, 0);
        player.getWorld().spawnParticle(Particle.END_ROD, loc, 30, 0.4, 0.6, 0.4, 0.02);
    }
}
