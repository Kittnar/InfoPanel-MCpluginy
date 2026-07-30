package cz.kittnar.gadgets.gadget.impl;

import cz.kittnar.gadgets.KittnarGadgetsPlugin;
import cz.kittnar.gadgets.gadget.Gadget;
import cz.kittnar.gadgets.model.GadgetDefinition;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.List;

/**
 * "Lahev se vzkazem" - hodí čistě vizuální lahvičku v oblouku před hráče,
 * u dopadu se rozstříkne a hráči v action baru ukáže náhodný "vzkaz z moře".
 */
public final class MessageBottleGadget implements Gadget {

    private static final GadgetDefinition DEFINITION = new GadgetDefinition(
            "message_bottle",
            "Lahev se vzkazem",
            "Hodíš lahev se vzkazem, která se rozstříkne o hladinu.",
            Material.GLASS_BOTTLE,
            12
    );

    private static final List<String> MESSAGES = List.of(
            "Moře ti přeje šťastný úlovek!",
            "Kdesi v hlubinách čeká legendární ryba...",
            "Kittnar tě zdraví z druhého konce oceánu.",
            "Vítr je příznivý, vypluj na moře!"
    );

    @Override
    public GadgetDefinition definition() {
        return DEFINITION;
    }

    @Override
    public void activate(Player player, KittnarGadgetsPlugin plugin) {
        player.getWorld().playSound(player.getLocation(), Sound.ITEM_BOTTLE_FILL, 0.7f, 1f);

        Location start = player.getEyeLocation();
        Location direction = player.getLocation().getDirection().normalize();

        new BukkitRunnable() {
            int step = 0;

            @Override
            public void run() {
                if (!player.isOnline() || step > 14) {
                    Location splash = start.clone().add(direction.clone().multiply(4));
                    player.getWorld().spawnParticle(Particle.SPLASH, splash, 25, 0.3, 0.1, 0.3, 0.05);
                    player.getWorld().playSound(splash, Sound.ENTITY_FISHING_BOBBER_SPLASH, 1f, 1f);
                    player.sendActionBar(Component.text(
                            MESSAGES.get((int) (Math.random() * MESSAGES.size())), NamedTextColor.AQUA));
                    cancel();
                    return;
                }
                double progress = step / 14.0;
                double arcHeight = Math.sin(progress * Math.PI) * 1.2;
                Location point = start.clone()
                        .add(direction.clone().multiply(progress * 4))
                        .add(0, arcHeight, 0);
                player.getWorld().spawnParticle(Particle.SPLASH, point, 1, 0, 0, 0, 0);
                step++;
            }
        }.runTaskTimer(plugin, 0L, 2L);
    }
}
