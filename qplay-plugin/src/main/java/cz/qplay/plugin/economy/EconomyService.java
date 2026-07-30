package cz.qplay.plugin.economy;

import cz.qplay.plugin.db.PlayerRepository;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.UUID;

/**
 * Jednoduchá vlastní ekonomika (coins/crates). Drží se přímo v tabulce
 * {@code players}, takže je automaticky vidět jak ve hře, tak ve webovém
 * panelu bez nutnosti duplikovat stav.
 *
 * <p>Pro budoucí rozšíření (např. napojení na Vault, aby coiny mohly
 * používat i jiné pluginy) stačí doimplementovat {@code net.milkbowl.vault.economy.Economy}
 * a delegovat na tuto třídu - proto je od začátku navržená jako samostatná služba.
 */
public final class EconomyService {

    private final PlayerRepository repository;
    private final FileConfiguration config;

    public EconomyService(PlayerRepository repository, FileConfiguration config) {
        this.repository = repository;
        this.config = config;
    }

    public boolean giveCoins(UUID target, long amount) {
        if (amount <= 0) return false;
        return repository.addCoins(target, amount);
    }

    public boolean takeCoins(UUID target, long amount) {
        if (amount <= 0) return false;
        return repository.addCoins(target, -amount);
    }

    public boolean giveCrates(UUID target, int amount) {
        if (amount <= 0) return false;
        return repository.addCrates(target, amount);
    }

    public boolean takeCrates(UUID target, int amount) {
        if (amount <= 0) return false;
        return repository.addCrates(target, -amount);
    }

    public long startingCoins() {
        return config.getLong("economy.starting-coins", 0L);
    }

    public int startingCrates() {
        return config.getInt("economy.starting-crates", 0);
    }
}
