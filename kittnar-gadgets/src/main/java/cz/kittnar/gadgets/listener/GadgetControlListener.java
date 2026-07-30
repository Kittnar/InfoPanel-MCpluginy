package cz.kittnar.gadgets.listener;

import cz.kittnar.gadgets.GadgetManager;
import cz.kittnar.gadgets.KittnarGadgetsPlugin;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Naslouchá pravému kliku s "Kittnar Gadget Box" (viz {@code config.yml: control-item})
 * a spouští jím aktuálně vybavený gadget.
 */
public final class GadgetControlListener implements Listener {

    private final KittnarGadgetsPlugin plugin;
    private final GadgetManager manager;

    public GadgetControlListener(KittnarGadgetsPlugin plugin, GadgetManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        int slot = plugin.getConfig().getInt("control-item.slot", 8);
        if (slot < 0) {
            return;
        }
        Player player = event.getPlayer();
        if (player.getInventory().getItem(slot) == null) {
            player.getInventory().setItem(slot, controlItem());
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        ItemStack item = event.getItem();
        if (item == null || item.getType() != controlMaterial()) {
            return;
        }
        if (!item.hasItemMeta() || !item.getItemMeta().hasDisplayName()) {
            return;
        }
        String expectedName = ChatColor.translateAlternateColorCodes('&',
                plugin.getConfig().getString("control-item.name", "&b&lKittnar Gadget Box"));
        if (!expectedName.equals(item.getItemMeta().getDisplayName())) {
            return;
        }

        event.setCancelled(true);
        String error = manager.activateEquipped(event.getPlayer());
        if (error != null) {
            event.getPlayer().sendMessage(error);
        }
    }

    private Material controlMaterial() {
        String name = plugin.getConfig().getString("control-item.material", "NAUTILUS_SHELL");
        Material material = Material.matchMaterial(name);
        return material != null ? material : Material.NAUTILUS_SHELL;
    }

    private ItemStack controlItem() {
        ItemStack item = new ItemStack(controlMaterial());
        var meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&',
                plugin.getConfig().getString("control-item.name", "&b&lKittnar Gadget Box")));
        meta.setLore(java.util.List.of(ChatColor.GRAY + "Pravým klikem aktivuješ vybavený gadget.",
                ChatColor.GRAY + "Otevři " + ChatColor.AQUA + "/gadgets" + ChatColor.GRAY + " pro výběr."));
        item.setItemMeta(meta);
        return item;
    }
}
