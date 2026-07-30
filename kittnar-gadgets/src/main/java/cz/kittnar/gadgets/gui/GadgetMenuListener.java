package cz.kittnar.gadgets.gui;

import cz.kittnar.gadgets.GadgetManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public final class GadgetMenuListener implements Listener {

    private final GadgetManager manager;

    public GadgetMenuListener(GadgetManager manager) {
        this.manager = manager;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof GadgetMenuHolder)) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || !clicked.hasItemMeta()) {
            return;
        }
        String gadgetId = clicked.getItemMeta().getPersistentDataContainer()
                .get(GadgetKeys.GADGET_ID, PersistentDataType.STRING);
        if (gadgetId == null) {
            return;
        }

        boolean currentlyEquipped = manager.equipped(player.getUniqueId()).map(gadgetId::equals).orElse(false);
        if (currentlyEquipped) {
            manager.unequip(player);
            player.sendMessage(ChatColor.GRAY + "Gadget odebrán.");
        } else {
            String error = manager.equip(player, gadgetId);
            if (error != null) {
                player.sendMessage(error);
            } else {
                player.sendMessage(ChatColor.GREEN + "Gadget vybaven!");
            }
        }
        player.closeInventory();
    }
}
