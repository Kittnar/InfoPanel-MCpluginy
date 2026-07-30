package cz.kittnar.gadgets;

import cz.kittnar.gadgets.api.ApiServer;
import cz.kittnar.gadgets.command.GadgetsCommand;
import cz.kittnar.gadgets.command.KittnarAdminCommand;
import cz.kittnar.gadgets.db.Database;
import cz.kittnar.gadgets.db.GadgetRepository;
import cz.kittnar.gadgets.gui.GadgetMenuListener;
import cz.kittnar.gadgets.listener.GadgetControlListener;
import cz.kittnar.gadgets.registry.GadgetRegistry;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

/**
 * Kittnar Gadgets - originální sada kosmetických gadgetů (rybářské/mořeplavecké
 * téma) s vlastním REST API pro budoucí propojení s webovým obchodem/panelem.
 *
 * <p>Jde o samostatný produkt nezávislý na QPlay (viz README.md v kořeni
 * monorepa, sekce "Kittnar Gadgets") - má vlastní úložiště dat a vlastní
 * značku, ale používá stejné technologické principy (Paper plugin, HikariCP,
 * REST API) jako qplay-plugin.
 */
public final class KittnarGadgetsPlugin extends JavaPlugin {

    private Database database;
    private GadgetManager gadgetManager;
    private ApiServer apiServer;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        try {
            this.database = new Database(getConfig(), getDataFolder());
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "Nepodařilo se inicializovat úložiště - plugin se vypíná.", e);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        GadgetRegistry registry = new GadgetRegistry();
        GadgetRepository repository = new GadgetRepository(database);
        this.gadgetManager = new GadgetManager(this, registry, repository);

        registerCommands();
        registerListeners();
        startApiServerIfEnabled();

        getLogger().info("Kittnar Gadgets nastartován s " + registry.all().size() + " gadgety.");
    }

    @Override
    public void onDisable() {
        if (apiServer != null) {
            apiServer.stop();
        }
        if (database != null) {
            database.close();
        }
    }

    private void registerCommands() {
        var gadgetsCommand = new GadgetsCommand(this, gadgetManager);
        getCommand("gadgets").setExecutor(gadgetsCommand);
        getCommand("gadgets").setTabCompleter(gadgetsCommand);

        var adminCommand = new KittnarAdminCommand(this, gadgetManager);
        getCommand("kittnar").setExecutor(adminCommand);
        getCommand("kittnar").setTabCompleter(adminCommand);
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new GadgetControlListener(this, gadgetManager), this);
        getServer().getPluginManager().registerEvents(new GadgetMenuListener(gadgetManager), this);
    }

    private void startApiServerIfEnabled() {
        if (!getConfig().getBoolean("api.enabled", true)) {
            return;
        }
        try {
            this.apiServer = new ApiServer(this, gadgetManager);
            apiServer.start();
        } catch (Exception e) {
            getLogger().log(Level.WARNING, "Nepodařilo se nastartovat REST API - gadgety ve hře fungují dál normálně.", e);
        }
    }

    public GadgetManager gadgetManager() {
        return gadgetManager;
    }
}
