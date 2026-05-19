package lincasino.util;

import lincasino.LinCasino;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

public class ConfigManager {

    private final LinCasino plugin;
    private File chipsFile;
    private FileConfiguration chipsConfig;

    public ConfigManager(LinCasino plugin) {
        this.plugin = plugin;
    }

    public void loadChipsFile() {
        chipsFile = new File(plugin.getDataFolder(), "chips.yml");

        if (!chipsFile.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                chipsFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        chipsConfig = YamlConfiguration.loadConfiguration(chipsFile);
    }

    public void saveChipsFile() {
        try {
            chipsConfig.save(chipsFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public FileConfiguration getChipsConfig() {
        return chipsConfig;
    }
}