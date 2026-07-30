package cz.kittnar.gadgets.gui;

import cz.kittnar.gadgets.GadgetManager;
import cz.kittnar.gadgets.gadget.Gadget;
import cz.kittnar.gadgets.model.GadgetDefinition;
import cz.kittnar.gadgets.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.List;
import java.util.Set;

/** Sestaví inventářové GUI se všemi gadgety pro daného hráče. */
public final class GadgetMenuGui {

    public static final String TITLE = "§8§lKittnar Gadgety";

    private GadgetMenuGui() {
    }

    public static Inventory build(Player player, GadgetManager manager) {
        GadgetMenuHolder holder = new GadgetMenuHolder();
        List<Gadget> gadgets = manager.registry().all();
        int size = Math.max(9, ((gadgets.size() / 9) + 1) * 9);
        Inventory inventory = Bukkit.createInventory(holder, size, TITLE);
        holder.setInventory(inventory);

        Set<String> owned = manager.owned(player.getUniqueId());
        String equipped = manager.equipped(player.getUniqueId()).orElse(null);

        for (Gadget gadget : gadgets) {
            GadgetDefinition def = gadget.definition();
            boolean isOwned = owned.contains(def.id());
            boolean isEquipped = def.id().equals(equipped);

            var builder = new ItemBuilder(isOwned ? def.icon() : Material.GRAY_DYE)
                    .name((isOwned ? "&b&l" : "&7&l") + def.displayName() + (isEquipped ? " &a(vybaveno)" : ""))
                    .lore(
                            "&7" + def.description(),
                            "",
                            "&7Cooldown: &f" + def.cooldownSeconds() + "s",
                            isOwned
                                    ? (isEquipped ? "&7Klikni pro &codebrání" : "&7Klikni pro &avybavení")
                                    : "&c🔒 Zamčeno"
                    )
                    .tag(GadgetKeys.GADGET_ID, def.id());

            inventory.addItem(builder.build());
        }

        return inventory;
    }
}
