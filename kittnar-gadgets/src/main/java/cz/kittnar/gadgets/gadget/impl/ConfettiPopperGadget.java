package cz.kittnar.gadgets.gadget.impl;

import cz.kittnar.gadgets.KittnarGadgetsPlugin;
import cz.kittnar.gadgets.gadget.Gadget;
import cz.kittnar.gadgets.model.GadgetDefinition;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

/** "Síťové konfety" - čistě vizuální barevná exploze bez jakéhokoliv poškození okolí. */
public final class ConfettiPopperGadget implements Gadget {

    private static final GadgetDefinition DEFINITION = new GadgetDefinition(
            "confetti_popper",
            "Síťové konfety",
            "Odpálí barevnou konfetovou explozi ze staré rybářské sítě.",
            Material.STRING,
            10
    );

    private static final Color[] COLORS = {
            Color.fromRGB(0x2AA7E5), Color.fromRGB(0xE5342A), Color.fromRGB(0xF2C11A), Color.fromRGB(0x2AE58F)
    };

    @Override
    public GadgetDefinition definition() {
        return DEFINITION;
    }

    @Override
    public void activate(Player player, KittnarGadgetsPlugin plugin) {
        Location loc = player.getLocation().add(0, 1.2, 0);
        player.getWorld().playSound(loc, Sound.ENTITY_FIREWORK_ROCKET_TWINKLE, 0.9f, 1.3f);

        for (Color color : COLORS) {
            Particle.DustOptions dust = new Particle.DustOptions(color, 1.4f);
            player.getWorld().spawnParticle(Particle.DUST, loc, 18, 0.6, 0.6, 0.6, 0, dust);
        }
        player.getWorld().spawnParticle(Particle.FIREWORK, loc, 12, 0.4, 0.4, 0.4, 0.05);
    }
}
