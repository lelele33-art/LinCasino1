package lincasino.economy;

import lincasino.LinCasino;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public class EconomyProvider {

    private final LinCasino plugin;
    private Economy economy;
    private boolean enabled;

    public EconomyProvider(LinCasino plugin) {
        this.plugin = plugin;
    }

    public void setupEconomy() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            enabled = false;
            plugin.getLogger().warning("Vault не найден. Экономика сервера отключена.");
            return;
        }

        RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);

        if (rsp == null) {
            enabled = false;
            plugin.getLogger().warning("Экономический провайдер не найден.");
            return;
        }

        economy = rsp.getProvider();
        enabled = economy != null;

        if (enabled) {
            plugin.getLogger().info("Vault экономика подключена.");
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public double getBalance(Player player) {
        if (!enabled) {
            return 0;
        }
        return economy.getBalance(player);
    }

    public boolean withdraw(Player player, double amount) {
        if (!enabled) {
            return false;
        }

        if (economy.getBalance(player) < amount) {
            return false;
        }

        economy.withdrawPlayer(player, amount);
        return true;
    }

    public void deposit(Player player, double amount) {
        if (!enabled) {
            return;
        }

        economy.depositPlayer(player, amount);
    }
}