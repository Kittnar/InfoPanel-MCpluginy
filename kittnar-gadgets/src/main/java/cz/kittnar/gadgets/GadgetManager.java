package cz.kittnar.gadgets;

import cz.kittnar.gadgets.db.GadgetRepository;
import cz.kittnar.gadgets.gadget.Gadget;
import cz.kittnar.gadgets.registry.GadgetRegistry;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Spojuje registr gadgetů, DB vrstvu a cooldowny do jednoho použitelného API
 * pro GUI, příkazy i REST vrstvu.
 */
public final class GadgetManager {

    private final KittnarGadgetsPlugin plugin;
    private final GadgetRegistry registry;
    private final GadgetRepository repository;

    /** hráč -> (gadget id -> čas, kdy cooldown vyprší, v ms epoch) */
    private final Map<UUID, Map<String, Long>> cooldowns = new ConcurrentHashMap<>();

    public GadgetManager(KittnarGadgetsPlugin plugin, GadgetRegistry registry, GadgetRepository repository) {
        this.plugin = plugin;
        this.registry = registry;
        this.repository = repository;
    }

    public GadgetRegistry registry() {
        return registry;
    }

    public GadgetRepository repository() {
        return repository;
    }

    public Set<String> owned(UUID player) {
        return repository.ownedGadgets(player);
    }

    public boolean unlock(UUID player, String gadgetId) {
        return registry.find(gadgetId).isPresent() && repository.unlock(player, gadgetId);
    }

    public Optional<String> equipped(UUID player) {
        return repository.equippedGadget(player);
    }

    /** @return null pokud se povedlo, jinak lokalizovaná chybová zpráva */
    public String equip(Player player, String gadgetId) {
        if (registry.find(gadgetId).isEmpty()) {
            return message("gadget-locked");
        }
        if (!repository.owns(player.getUniqueId(), gadgetId)) {
            return message("gadget-locked");
        }
        repository.setEquippedGadget(player.getUniqueId(), gadgetId);
        return null;
    }

    public void unequip(Player player) {
        repository.clearEquippedGadget(player.getUniqueId());
    }

    /**
     * Aktivuje aktuálně vybavený gadget hráče (voláno z {@code GadgetControlListener}).
     * @return chybová zpráva k odeslání hráči, nebo null pokud proběhla aktivace v pořádku
     */
    public String activateEquipped(Player player) {
        Optional<String> equippedId = repository.equippedGadget(player.getUniqueId());
        if (equippedId.isEmpty()) {
            return message("no-gadget-equipped");
        }
        Optional<Gadget> gadget = registry.find(equippedId.get());
        if (gadget.isEmpty()) {
            return message("no-gadget-equipped");
        }

        long remaining = remainingCooldownSeconds(player.getUniqueId(), gadget.get());
        if (remaining > 0) {
            return message("gadget-cooldown").replace("%seconds%", String.valueOf(remaining));
        }

        gadget.get().activate(player, plugin);
        startCooldown(player.getUniqueId(), gadget.get());
        return null;
    }

    public long remainingCooldownSeconds(UUID player, Gadget gadget) {
        Long expiresAt = cooldowns.getOrDefault(player, Map.of()).get(gadget.id());
        if (expiresAt == null) return 0;
        long remainingMs = expiresAt - System.currentTimeMillis();
        return Math.max(0, (remainingMs + 999) / 1000);
    }

    private void startCooldown(UUID player, Gadget gadget) {
        long expiresAt = System.currentTimeMillis() + gadget.definition().cooldownSeconds() * 1000L;
        cooldowns.computeIfAbsent(player, k -> new ConcurrentHashMap<>()).put(gadget.id(), expiresAt);
    }

    private String message(String key) {
        String prefix = plugin.getConfig().getString("messages.prefix", "");
        String raw = plugin.getConfig().getString("messages." + key, key);
        return ChatColor.translateAlternateColorCodes('&', prefix + raw);
    }
}
