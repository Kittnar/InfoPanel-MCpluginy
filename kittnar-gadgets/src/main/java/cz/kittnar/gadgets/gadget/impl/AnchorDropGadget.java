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

/** "Kotva na zádech" - komediální efekt "těžké kotvy": krátké zpomalení, prach a hlasité dunění. */
public final class AnchorDropGadget implements Gadget {

    private static final GadgetDefinition DEFINITION = new GadgetDefinition(
            "anchor_drop",
            "Kotva na zádech",
            "Na chvíli tě zatíží neviditelná kotva - efektní dunění a obláček prachu.",
            Material.ANVIL,
            18
    );

    @Override
    public GadgetDefinition definition() {
        return DEFINITION;
    }

    @Override
    public void activate(Player player, KittnarGadgetsPlugin plugin) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 3 * 20, 1, true, true));
        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1f, 0.7f);

        Location loc = player.getLocation();
        player.getWorld().spawnParticle(Particle.CLOUD, loc, 20, 0.5, 0.05, 0.5, 0.02);
        player.getWorld().spawnParticle(Particle.CRIT, loc.add(0, 0.2, 0), 10, 0.4, 0.1, 0.4, 0.1);
    }
}
