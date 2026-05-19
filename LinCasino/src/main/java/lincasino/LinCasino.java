package lincasino;

import lincasino.casino.CasinoManager;
import lincasino.casino.RoulettManager;
import lincasino.command.CasinoCommand;
import lincasino.economy.EconomyProvider;
import lincasino.listener.CasinoListener;
import lincasino.util.ConfigManager;
import org.bukkit.plugin.java.JavaPlugin;
import lincasino.listener.WorldSlotsListener;
import lincasino.game.slots.WorldSlotsManager;

public class LinCasino extends JavaPlugin {

    private CasinoManager casinoManager;
    private WorldSlotsManager worldSlotsManager;
    private RoulettManager rouletteManager;
    private ConfigManager configManager;
    private EconomyProvider economyProvider;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        configManager = new ConfigManager(this);
        configManager.loadChipsFile();

        economyProvider = new EconomyProvider(this);
        economyProvider.setupEconomy();

        casinoManager = new CasinoManager(this);
        worldSlotsManager = new WorldSlotsManager();
        rouletteManager = new RoulettManager(this);

        if (getCommand("casino") != null) {
            getCommand("casino").setExecutor(new CasinoCommand(this));
        }

        getServer().getPluginManager().registerEvents(new CasinoListener(this), this);

        getLogger().info("LinCasino включен!");

        getServer().getPluginManager().registerEvents(
                new WorldSlotsListener(this),
                this
        );
        worldSlotsManager = new WorldSlotsManager();

    }

    public WorldSlotsManager getWorldSlotsManager() {
        return worldSlotsManager;
    }

    @Override
    public void onDisable() {
        if (casinoManager != null) {
        }

        getLogger().info("LinCasino выключен!");
    }

    public CasinoManager getCasinoManager() {
        return casinoManager;
    }

    public WorldSlotsManager getSlotsManager() {
        return worldSlotsManager;
    }

    public RoulettManager getRouletteManager() {
        return rouletteManager;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public EconomyProvider getEconomyProvider() {
        return economyProvider;
    }
}