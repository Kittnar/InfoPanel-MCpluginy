package cz.kittnar.gadgets.registry;

import cz.kittnar.gadgets.gadget.Gadget;
import cz.kittnar.gadgets.gadget.impl.AnchorDropGadget;
import cz.kittnar.gadgets.gadget.impl.BubbleTrailGadget;
import cz.kittnar.gadgets.gadget.impl.ConfettiPopperGadget;
import cz.kittnar.gadgets.gadget.impl.DolphinCompanionGadget;
import cz.kittnar.gadgets.gadget.impl.FishermanDanceGadget;
import cz.kittnar.gadgets.gadget.impl.GlowingLureGadget;
import cz.kittnar.gadgets.gadget.impl.MessageBottleGadget;
import cz.kittnar.gadgets.gadget.impl.UmbrellaGlideGadget;
import cz.kittnar.gadgets.model.GadgetDefinition;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Centrální registr všech originálních Kittnar gadgetů. Nový gadget se přidá
 * tak, že se implementuje {@link Gadget} a zaregistruje zde - GUI, DB vrstva
 * i REST API ho pak automaticky nabídnou.
 */
public final class GadgetRegistry {

    private final Map<String, Gadget> gadgets = new LinkedHashMap<>();

    public GadgetRegistry() {
        register(new UmbrellaGlideGadget());
        register(new BubbleTrailGadget());
        register(new DolphinCompanionGadget());
        register(new MessageBottleGadget());
        register(new ConfettiPopperGadget());
        register(new FishermanDanceGadget());
        register(new GlowingLureGadget());
        register(new AnchorDropGadget());
    }

    private void register(Gadget gadget) {
        gadgets.put(gadget.id(), gadget);
    }

    public Optional<Gadget> find(String id) {
        return Optional.ofNullable(gadgets.get(id));
    }

    public List<Gadget> all() {
        return List.copyOf(gadgets.values());
    }

    public List<GadgetDefinition> allDefinitions() {
        return gadgets.values().stream().map(Gadget::definition).toList();
    }
}
