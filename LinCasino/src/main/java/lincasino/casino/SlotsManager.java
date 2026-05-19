package lincasino.casino;

import lincasino.LinCasino;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SlotsManager {

    private final LinCasino plugin;
    private final Random random = new Random();
    private final ConcurrentHashMap<UUID, Boolean> spinning = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Long> cooldowns = new ConcurrentHashMap<>();

    public SlotsManager(LinCasino plugin) {
        this.plugin = plugin;
    }

    public boolean isSpinning(Player player) {
        return spinning.getOrDefault(player.getUniqueId(), false);
    }

    public void startSpin(Player player, Inventory inv) {
        if (isSpinning(player)) {
            player.sendMessage("§cСлоты уже крутятся.");
            return;
        }

        long cooldownMillis = plugin.getConfig().getLong("slots.cooldown-seconds", 3) * 1000L;
        long now = System.currentTimeMillis();
        long lastUse = cooldowns.getOrDefault(player.getUniqueId(), 0L);

        if (now - lastUse < cooldownMillis) {
            long left = (cooldownMillis - (now - lastUse)) / 1000L + 1;
            player.sendMessage("§cПодожди §e" + left + " §cсек. перед следующей игрой.");
            return;
        }

        double cost = plugin.getConfig().getDouble("slots.cost", 25);

        if (!plugin.getCasinoManager().withdraw(player, cost)) {
            player.sendMessage("§cУ тебя недостаточно средств для игры в слоты!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }

        cooldowns.put(player.getUniqueId(), now);
        spinning.put(player.getUniqueId(), true);

        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    spinning.remove(player.getUniqueId());
                    cancel();
                    return;
                }

                inv.setItem(11, new ItemStack(randomSymbol()));
                inv.setItem(13, new ItemStack(randomSymbol()));
                inv.setItem(15, new ItemStack(randomSymbol()));

                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 0.7f, 1.5f);
                ticks++;

                if (ticks >= 18) {
                    cancel();

                    Material a;
                    Material b;
                    Material c;

                    double roll = Math.random();

                    if (roll < 0.10) {
                        a = randomSymbol();
                        b = a;
                        c = a;
                    } else if (roll < 0.35) {
                        a = randomSymbol();
                        b = a;
                        c = randomDifferentSymbol(a);
                    } else {
                        a = randomSymbol();
                        b = randomSymbol();
                        c = randomSymbol();
                    }

                    inv.setItem(11, new ItemStack(a));
                    inv.setItem(13, new ItemStack(b));
                    inv.setItem(15, new ItemStack(c));

                    handleReward(player, a, b, c);
                    spinning.remove(player.getUniqueId());
                }
            }
        }.runTaskTimer(plugin, 0L, 3L);
    }

    private Material randomSymbol() {
        int chance = random.nextInt(100) + 1;

        if (chance <= 5) return Material.NETHER_STAR;
        if (chance <= 18) return Material.DIAMOND;
        if (chance <= 35) return Material.EMERALD;
        if (chance <= 55) return Material.GOLD_INGOT;
        if (chance <= 75) return Material.IRON_INGOT;
        return Material.REDSTONE;
    }

    private Material randomDifferentSymbol(Material original) {
        Material material;
        do {
            material = randomSymbol();
        } while (material == original);
        return material;
    }

    private void handleReward(Player player, Material a, Material b, Material c) {
        double twoMatchReward = plugin.getConfig().getDouble("slots.two-match-reward", 40);
        double threeMatchReward = plugin.getConfig().getDouble("slots.three-match-reward", 120);
        double jackpotReward = plugin.getConfig().getDouble("slots.jackpot-reward", 500);

        if (a == Material.NETHER_STAR && b == Material.NETHER_STAR && c == Material.NETHER_STAR) {
            plugin.getCasinoManager().deposit(player, jackpotReward);

            String amount = plugin.getCasinoManager().formatAmount(jackpotReward);
            Bukkit.broadcastMessage("§6§l[КАЗИНО] §e" + player.getName() + " §aсорвал(а) ДЖЕКПОТ: §6" + amount + "§a!");
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
            return;
        }

        if (a == b && b == c) {
            plugin.getCasinoManager().deposit(player, threeMatchReward);
            player.sendMessage("§aТри одинаковых! Ты выиграл(а) §e" +
                    plugin.getCasinoManager().formatAmount(threeMatchReward) + "§a!");
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
            return;
        }

        if (a == b || a == c || b == c) {
            plugin.getCasinoManager().deposit(player, twoMatchReward);
            player.sendMessage("§aДва совпадения! Ты выиграл(а) §e" +
                    plugin.getCasinoManager().formatAmount(twoMatchReward) + "§a!");
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
            return;
        }

        player.sendMessage("§cНичего не выпало. Ты проиграл(а) ставку.");
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1f, 1f);
    }
}