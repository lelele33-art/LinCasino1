package lincasino;

import lincasino.casino.CasinoManager;
import lincasino.casino.RoulettManager;
import lincasino.casino.SlotsManager;
import lincasino.command.CasinoCommand;
import lincasino.economy.EconomyProvider;
import lincasino.game.slots.WorldSlotsManager;
import lincasino.listener.CasinoListener;
import lincasino.listener.WorldSlotsListener;
import lincasino.util.ConfigManager;
import org.bukkit.plugin.java.JavaPlugin;
import lincasino.listener.BetChatListener;
import lincasino.casino.BetManager;
import lincasino.game.crash.CrashGame;
import lincasino.listener.CrashListener;
import lincasino.game.roulette.WorldRoulette;
import lincasino.listener.WorldRouletteListener;

public class LinCasino extends JavaPlugin {

    private CasinoManager casinoManager;
    private SlotsManager slotsManager;
    private WorldSlotsManager worldSlotsManager;
    private RoulettManager rouletteManager;
    private ConfigManager configManager;
    private EconomyProvider economyProvider;
    private BetManager betManager;
    private CrashGame crashGame;
    private WorldRoulette worldRoulette;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        configManager = new ConfigManager(this);
        configManager.loadChipsFile();

        economyProvider = new EconomyProvider(this);
        economyProvider.setupEconomy();

        casinoManager = new CasinoManager(this);
        betManager = new BetManager(this);
        slotsManager = new SlotsManager(this);
        worldSlotsManager = new WorldSlotsManager();
        rouletteManager = new RoulettManager(this);
        crashGame = new CrashGame(this, betManager);
        worldRoulette = new WorldRoulette(this, betManager);

        if (getCommand("casino") != null) {
            getCommand("casino").setExecutor(new CasinoCommand(this));
        }

        getServer().getPluginManager().registerEvents(new CasinoListener(this), this);
        getServer().getPluginManager().registerEvents(new WorldSlotsListener(this), this);
        getServer().getPluginManager().registerEvents(new BetChatListener(this), this);
        getServer().getPluginManager().registerEvents(new CrashListener(this), this);
        getServer().getPluginManager().registerEvents(new WorldRouletteListener(this), this);
        getLogger().info("LinCasino включен!");
    }

    @Override
    public void onDisable() {

        if (worldRoulette != null) {
            worldRoulette.cleanup();
        }

        if (crashGame != null) {
            crashGame.cleanupAll();
        }

        getLogger().info("LinCasino выключен!");
    }

    public CasinoManager getCasinoManager() {
        return casinoManager;
    }

    public SlotsManager getSlotsManager() {
        return slotsManager;
    }

    public WorldSlotsManager getWorldSlotsManager() {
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

    public BetManager getBetManager() {
        return betManager;
    }
    public CrashGame getCrashGame() {
        return crashGame;
    }
    public WorldRoulette getWorldRoulette() {
        return worldRoulette;
    }
}