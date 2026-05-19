package lincasino.casino;

import lincasino.LinCasino;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CasinoManager {

    private final LinCasino plugin;
    private final Map<UUID, Integer> chips = new HashMap<>();

    public CasinoManager(LinCasino plugin) {
        this.plugin = plugin;
    }

    public int getChips(Player player) {
        return chips.getOrDefault(player.getUniqueId(), 0);
    }

    public void addChips(Player player, int amount) {
        if (amount <= 0) return;
        chips.put(player.getUniqueId(), getChips(player) + amount);
    }

    public boolean removeChips(Player player, int amount) {
        if (amount <= 0) return false;

        int current = getChips(player);
        if (current < amount) {
            return false;
        }

        chips.put(player.getUniqueId(), current - amount);
        return true;
    }

    public boolean isMoneyMode() {
        return plugin.getConfig().getBoolean("casino.money-mode", false);
    }

    public boolean canUseExchange() {
        return !isMoneyMode()
                && plugin.getConfig().getBoolean("exchange.enabled", true)
                && plugin.getEconomyProvider() != null
                && plugin.getEconomyProvider().isEnabled();
    }

    public boolean buyChips(Player player, int amount) {
        if (amount <= 0 || !canUseExchange()) {
            return false;
        }

        double buyPrice = plugin.getConfig().getDouble("exchange.buy-price", 10.0);
        double total = buyPrice * amount;

        if (!plugin.getEconomyProvider().withdraw(player, total)) {
            return false;
        }

        addChips(player, amount);
        return true;
    }

    public boolean sellChips(Player player, int amount) {
        if (amount <= 0 || !canUseExchange()) {
            return false;
        }

        if (!removeChips(player, amount)) {
            return false;
        }

        double sellPrice = plugin.getConfig().getDouble("exchange.sell-price", 7.0);
        double total = sellPrice * amount;

        plugin.getEconomyProvider().deposit(player, total);
        return true;
    }

    public void deposit(Player player, double amount) {
        if (amount <= 0) return;

        if (isMoneyMode()) {
            plugin.getEconomyProvider().deposit(player, amount);
        } else {
            addChips(player, (int) Math.round(amount));
        }
    }

    public boolean withdraw(Player player, double amount) {
        if (amount <= 0) return false;

        if (isMoneyMode()) {
            return plugin.getEconomyProvider().withdraw(player, amount);
        } else {
            return removeChips(player, (int) Math.round(amount));
        }
    }

    public String formatAmount(double amount) {
        if (isMoneyMode()) {
            return String.format("%.2f$", amount);
        } else {
            return String.valueOf((int) Math.round(amount)) + " фишек";
        }
    }

    public double getBalance(Player player) {
        if (isMoneyMode()) {
            return plugin.getEconomyProvider().getBalance(player);
        } else {
            return getChips(player);
        }
    }
}