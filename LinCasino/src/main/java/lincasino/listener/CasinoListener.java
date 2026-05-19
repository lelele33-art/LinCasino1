package lincasino.listener;

import lincasino.LinCasino;
import lincasino.casino.RoulettManager;
import lincasino.command.CasinoCommand;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Inventory;
import lincasino.game.slots.*;

public class CasinoListener implements Listener {

    private final LinCasino plugin;

    public CasinoListener(LinCasino plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        Player player = (Player) event.getWhoClicked();
        String title = event.getView().getTitle();
        ItemStack clicked = event.getCurrentItem();

        if (clicked == null || clicked.getType() == Material.AIR) return;

        if (title.equals("§2Казино")) {
            event.setCancelled(true);

            switch (clicked.getType()) {
                case EMERALD:
                    handleSimpleGame(player);
                    return;

                case DIAMOND:
                    new CasinoCommand(plugin).openSlotsMenu(player);
                    return;

                case SUNFLOWER:
                    new CasinoCommand(plugin).openRouletteMenu(player);
                    return;

                case CHEST:
                    if (plugin.getCasinoManager().canUseExchange()) {
                        new CasinoCommand(plugin).openExchangeMenu(player);
                    } else {
                        player.sendMessage("§cОбменник сейчас недоступен.");
                        player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
                    }
                    return;

                default:
                    return;
            }
        }

        if (title.equals("§1Слоты")) {
            event.setCancelled(true);

            if (clicked.getType() == Material.EMERALD_BLOCK) {
                plugin.getSlotsManager().startSpin(player, event.getInventory());
                return;
            }

            if (clicked.getType() == Material.ARROW) {
                new CasinoCommand(plugin).openMainMenu(player);
            }
            return;
        }

        if (title.equals("§4Рулетка")) {
            event.setCancelled(true);

            if (clicked.getType() == Material.RED_WOOL) {
                plugin.getRouletteManager().setSelectedColor(player, RoulettManager.RouletteColor.RED);
                new CasinoCommand(plugin).openRouletteMenu(player);
                return;
            }

            if (clicked.getType() == Material.LIME_WOOL) {
                plugin.getRouletteManager().setSelectedColor(player, RoulettManager.RouletteColor.GREEN);
                new CasinoCommand(plugin).openRouletteMenu(player);
                return;
            }

            if (clicked.getType() == Material.BLACK_WOOL) {
                plugin.getRouletteManager().setSelectedColor(player, RoulettManager.RouletteColor.BLACK);
                new CasinoCommand(plugin).openRouletteMenu(player);
                return;
            }

            if (clicked.getType() == Material.EMERALD_BLOCK) {
                plugin.getRouletteManager().startSpin(player, event.getInventory());
                return;
            }

            if (clicked.getType() == Material.ARROW) {
                new CasinoCommand(plugin).openMainMenu(player);
            }
            return;
        }

        if (title.equals("§6Обменник")) {
            event.setCancelled(true);

            String name = clicked.hasItemMeta() && clicked.getItemMeta() != null && clicked.getItemMeta().hasDisplayName()
                    ? clicked.getItemMeta().getDisplayName()
                    : "";

            if (clicked.getType() == Material.ARROW) {
                new CasinoCommand(plugin).openMainMenu(player);
                return;
            }

            if (name.equals("§aКупить 1 фишку")) {
                handleBuyChips(player, 1);
                return;
            }

            if (name.equals("§aКупить 10 фишек")) {
                handleBuyChips(player, 10);
                return;
            }

            if (name.equals("§aКупить 64 фишки")) {
                handleBuyChips(player, 64);
                return;
            }

            if (name.equals("§cПродать 1 фишку")) {
                handleSellChips(player, 1);
                return;
            }

            if (name.equals("§cПродать 10 фишек")) {
                handleSellChips(player, 10);
                return;
            }

            if (name.equals("§cПродать все фишки")) {
                handleSellChips(player, plugin.getCasinoManager().getChips(player));
            }
        }
    }

    private void handleSimpleGame(Player player) {
        double cost = plugin.getConfig().getDouble("simple-game.cost", 10);

        if (!plugin.getCasinoManager().withdraw(player, cost)) {
            player.sendMessage(ChatColor.RED + "У тебя недостаточно средств!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }

        Inventory inv = org.bukkit.Bukkit.createInventory(null, 27, "§aОбычная игра");

        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, glass);
        }

        inv.setItem(13, new ItemStack(Material.SUNFLOWER));
        player.openInventory(inv);

        new org.bukkit.scheduler.BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    return;
                }

                Material material;
                if (ticks % 3 == 0) {
                    material = Material.REDSTONE_BLOCK;
                } else if (ticks % 3 == 1) {
                    material = Material.GOLD_BLOCK;
                } else {
                    material = Material.EMERALD_BLOCK;
                }

                inv.setItem(13, new ItemStack(material));
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_HAT, 0.7f, 1.4f);

                ticks++;

                if (ticks >= 12) {
                    cancel();

                    double roll = Math.random();
                    double win;

                    if (roll < 0.50) {
                        win = 0;
                    } else if (roll < 0.85) {
                        win = cost * 1.5;
                    } else if (roll < 0.98) {
                        win = cost * 2;
                    } else {
                        win = cost * 5;
                    }

                    if (win == 0) {
                        inv.setItem(13, new ItemStack(Material.REDSTONE_BLOCK));
                        player.sendMessage(ChatColor.RED + "Ты проиграл(а) " +
                                plugin.getCasinoManager().formatAmount(cost) + ChatColor.RED + "!");
                        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_LAND, 1f, 1f);
                    } else {
                        inv.setItem(13, new ItemStack(Material.EMERALD_BLOCK));
                        plugin.getCasinoManager().deposit(player, win);
                        player.sendMessage(ChatColor.GREEN + "Ты выиграл(а) " +
                                plugin.getCasinoManager().formatAmount(win) + ChatColor.GREEN + "!");
                        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
                    }

                    new org.bukkit.scheduler.BukkitRunnable() {
                        @Override
                        public void run() {
                            new CasinoCommand(plugin).openMainMenu(player);
                        }
                    }.runTaskLater(plugin, 25L);
                }
            }
        }.runTaskTimer(plugin, 0L, 4L);
    }

    private void handleBuyChips(Player player, int amount) {
        if (plugin.getCasinoManager().buyChips(player, amount)) {
            player.sendMessage("§aТы купил(а) §e" + amount + " §aфишек.");
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
        } else {
            player.sendMessage("§cНе удалось купить фишки.");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
        }

        new CasinoCommand(plugin).openExchangeMenu(player);
    }

    private void handleSellChips(Player player, int amount) {
        if (amount <= 0) {
            player.sendMessage("§cУ тебя нет фишек для продажи.");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            new CasinoCommand(plugin).openExchangeMenu(player);
            return;
        }

        if (plugin.getCasinoManager().sellChips(player, amount)) {
            player.sendMessage("§aТы продал(а) §e" + amount + " §aфишек.");
            player.playSound(player.getLocation(), Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 1f, 1f);
        } else {
            player.sendMessage("§cНе удалось продать фишки.");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
        }

        new CasinoCommand(plugin).openExchangeMenu(player);
    }
}