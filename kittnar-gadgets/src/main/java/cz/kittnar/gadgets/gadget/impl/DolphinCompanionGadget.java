package cz.kittnar.gadgets.gadget.impl;

import cz.kittnar.gadgets.KittnarGadgetsPlugin;
import cz.kittnar.gadgets.gadget.Gadget;
import cz.kittnar.gadgets.model.GadgetDefinition;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Dolphin;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * "Volání delfína" - přivolá dočasného přátelského delfína-společníka
 * (bez AI, neškodný, nezaútočí), který 12 sekund pluje kousek před hráčem
 * a pak beze stopy zmizí.
 */
public final class DolphinCompanionGadget implements Gadget {

    private static final GadgetDefinition DEFINITION = new GadgetDefinition(
            "dolphin_companion",
            "Volání delfína",
            "Přivolá přátelského delfína, který tě 12 sekund doprovází.",
            Material.PRISMARINE_SHARD,
            30
    );

    @Override
    public GadgetDefinition definition() {
        return DEFINITION;
    }

    @Override
    public void activate(Player player, KittnarGadgetsPlugin plugin) {
        Location spawnLoc = player.getLocation().add(
                player.getLocation().getDirection().normalize().multiply(2));
        spawnLoc.setY(Math.max(spawnLoc.getY(), player.getWorld().getSeaLevel() - 3));

        Dolphin dolphin = player.getWorld().spawn(spawnLoc, Dolphin.class, d -> {
            d.setAI(false);
            d.setInvulnerable(true);
            d.setSilent(false);
            d.setPersistent(false);
            d.setCustomNameVisible(false);
            d.setGravity(false);
        });

        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_DOLPHIN_AMBIENT, 0.8f, 1f);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline() || dolphin.isDead() || ticks >= 12 * 20) {
                    dolphin.remove();
                    cancel();
                    return;
                }
                Location target = player.getLocation()
                        .add(player.getLocation().getDirection().normalize().multiply(2.5))
                        .add(0, 0.5, 0);
                dolphin.teleport(target);
                ticks += 4;
            }
        }.runTaskTimer(plugin, 0L, 4L);
    }
}
