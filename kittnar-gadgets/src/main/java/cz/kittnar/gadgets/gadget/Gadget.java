package cz.kittnar.gadgets.gadget;

import cz.kittnar.gadgets.KittnarGadgetsPlugin;
import cz.kittnar.gadgets.model.GadgetDefinition;
import org.bukkit.entity.Player;

/** Herní chování gadgetu, spouštěné při pravém kliku s aktivním "Gadget Box". */
public interface Gadget {

    GadgetDefinition definition();

    void activate(Player player, KittnarGadgetsPlugin plugin);

    default String id() {
        return definition().id();
    }
}
