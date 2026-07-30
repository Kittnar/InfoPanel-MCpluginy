package cz.kittnar.gadgets.model;

import org.bukkit.Material;

/**
 * Statická definice jednoho gadgetu (ikona v menu, popis, cooldown...).
 * Chování při aktivaci implementuje {@link cz.kittnar.gadgets.gadget.Gadget}
 * se stejným {@code id}.
 */
public record GadgetDefinition(
        String id,
        String displayName,
        String description,
        Material icon,
        int cooldownSeconds
) {
}
