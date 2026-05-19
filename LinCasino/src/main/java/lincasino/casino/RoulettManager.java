package lincasino.casino;

import lincasino.LinCasino;
import lincasino.command.CasinoCommand;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class RoulettManager {

    public enum RouletteColor {
        RED,
        GREEN,
        BLACK
    }

    private final LinCasino plugin;
    private final Random random = new Random();
    private final ConcurrentHashMap<UUID, Boolean> spinning = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, RouletteColor> selectedColor = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, Long> cooldowns = new ConcurrentHashMap<>();

    public RoulettManager(LinCasino plugin) {
        this.plugin = plugin;
    }

    public boolean isSpinning(Player player) {
        return spinning.getOrDefault(player.getUniqueId(), false);
    }

    public void setSelectedColor(Player player, RouletteColor color) {
        selectedColor.put(player.getUniqueId(), color);
    }

    public RouletteColor getSelectedColor(Player player) {
        return selectedColor.getOrDefault(player.getUniqueId(), RouletteColor.RED);
    }

    public void startSpin(Player player, Inventory inv) {
        if (isSpinning(player)) {
            player.sendMessage("§cРулетка уже крутится.");
            return;
        }

        long cooldownMillis = plugin.getConfig().getLong("roulette.cooldown-seconds", 3) * 1000L;
        long now = System.currentTimeMillis();
        long lastUse = cooldowns.getOrDefault(player.getUniqueId(), 0L);

        if (now - lastUse < cooldownMillis) {
            long left = (cooldownMillis - (now - lastUse)) / 1000L + 1;
            player.sendMessage("§cПодожди §e" + left + " §cсек. перед следующей игрой.");
            return;
        }

        double cost = plugin.getConfig().getDouble("roulette.cost", 20);

        if (!plugin.getCasinoManager().withdraw(player, cost)) {
            player.sendMessage("§cУ тебя недостаточно средств для игры в рулетку!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }

        cooldowns.put(player.getUniqueId(), now);
        spinning.put(player.getUniqueId(), true);

        final int[] lineSlots = {11, 12, 13, 14, 15};

        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, new ItemStack(Material.GRAY_STAINED_GLASS_PANE));
        }

        RouletteColor[] strip = new RouletteColor[200];
        for (int i = 0; i < strip.length; i++) {
            strip[i] = randomColor();
        }

        int startIndex = random.nextInt(20);
        int finalIndex = 55 + random.nextInt(15);

        new BukkitRunnable() {
            int index = startIndex;
            int ticks = 0;
            int delayTicks = 2;
            int slowCounter = 0;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    spinning.remove(player.getUniqueId());
                    cancel();
                    return;
                }

                for (int i = 0; i < lineSlots.length; i++) {
                    RouletteColor color = strip[index + i];
                    inv.setItem(lineSlots[i], new ItemStack(getMaterial(color)));
                }

                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 0.6f, 1.4f);

                ticks++;
                index++;

                if (index >= finalIndex) {
                    cancel();

                    RouletteColor result = strip[finalIndex + 2];
                    blinkResult(player, inv, result);
                    return;
                }

                if (ticks > 12) {
                    slowCounter++;
                    if (slowCounter >= 5 && delayTicks < 5) {
                        slowCounter = 0;
                        delayTicks++;
                        restartTask(player, inv, strip, index, finalIndex, delayTicks);
                        cancel();
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 2L);
    }

    private void restartTask(Player player, Inventory inv, RouletteColor[] strip, int startIndex, int finalIndex, int delayTicks) {
        final int[] lineSlots = {11, 12, 13, 14, 15};

        new BukkitRunnable() {
            int index = startIndex;
            int ticks = 0;
            int localDelay = delayTicks;
            int slowCounter = 0;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    spinning.remove(player.getUniqueId());
                    cancel();
                    return;
                }

                for (int i = 0; i < lineSlots.length; i++) {
                    RouletteColor color = strip[index + i];
                    inv.setItem(lineSlots[i], new ItemStack(getMaterial(color)));
                }

                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 0.6f, 1.2f);

                ticks++;
                index++;

                if (index >= finalIndex) {
                    cancel();

                    RouletteColor result = strip[finalIndex + 2];
                    blinkResult(player, inv, result);
                    return;
                }

                if (ticks > 6) {
                    slowCounter++;
                    if (slowCounter >= 4 && localDelay < 6) {
                        slowCounter = 0;
                        localDelay++;
                        restartTask(player, inv, strip, index, finalIndex, localDelay);
                        cancel();
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, delayTicks);
    }

    private void blinkResult(Player player, Inventory inv, RouletteColor result) {
        RouletteColor selected = getSelectedColor(player);

        double cost = plugin.getConfig().getDouble("roulette.cost", 20);
        double reward = 0;

        if (selected == result) {
            if (result == RouletteColor.GREEN) {
                reward = plugin.getConfig().getDouble("roulette.green-reward", cost * 8);
            } else {
                reward = plugin.getConfig().getDouble("roulette.normal-reward", cost * 2);
            }
        }

        final double finalReward = reward;
        final Material resultMaterial = getMaterial(result);
        final int centerSlot = 13;

        new BukkitRunnable() {
            int blink = 0;
            boolean visible = true;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    spinning.remove(player.getUniqueId());
                    cancel();
                    return;
                }

                if (visible) {
                    inv.setItem(centerSlot, new ItemStack(resultMaterial));
                } else {
                    inv.setItem(centerSlot, new ItemStack(Material.AIR));
                }

                visible = !visible;
                blink++;

                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 0.7f, 1.6f);

                if (blink >= 8) {
                    cancel();

                    inv.setItem(centerSlot, new ItemStack(resultMaterial));

                    if (finalReward > 0) {
                        plugin.getCasinoManager().deposit(player, finalReward);
                        player.sendMessage("§aТы угадал(а) цвет и выиграл(а) §e"
                                + plugin.getCasinoManager().formatAmount(finalReward) + "§a!");
                        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
                    } else {
                        player.sendMessage("§cТы не угадал(а) цвет и проиграл(а) ставку.");
                        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1f, 1f);
                    }

                    spinning.remove(player.getUniqueId());

                    new BukkitRunnable() {
                        @Override
                        public void run() {
                            new CasinoCommand(plugin).openRouletteMenu(player);
                        }
                    }.runTaskLater(plugin, 30L);
                }
            }
        }.runTaskTimer(plugin, 0L, 6L);
    }

    private RouletteColor randomColor() {
        int chance = random.nextInt(100) + 1;

        if (chance <= 45) return RouletteColor.RED;
        if (chance <= 90) return RouletteColor.BLACK;
        return RouletteColor.GREEN;
    }

    private Material getMaterial(RouletteColor color) {
        switch (color) {
            case RED:
                return Material.RED_WOOL;
            case GREEN:
                return Material.LIME_WOOL;
            case BLACK:
            default:
                return Material.BLACK_WOOL;
        }
    }
}