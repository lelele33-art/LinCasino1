package lincasino.command;

import lincasino.LinCasino;
import lincasino.casino.RoulettManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Arrays;

public class CasinoCommand implements CommandExecutor {

    private final LinCasino plugin;

    public CasinoCommand(LinCasino plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (args.length >= 1 && args[0].equalsIgnoreCase("givechips")) {
            if (sender instanceof Player && !sender.isOp()) {
                sender.sendMessage("§cУ тебя нет прав на эту команду.");
                return true;
            }

            if (args.length < 3) {
                sender.sendMessage("§cИспользование: /casino givechips <ник> <кол-во>");
                return true;
            }

            Player target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                sender.sendMessage("§cИгрок не найден.");
                return true;
            }

            int amount;
            try {
                amount = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                sender.sendMessage("§cУкажи корректное число.");
                return true;
            }

            if (amount <= 0) {
                sender.sendMessage("§cКоличество должно быть больше 0.");
                return true;
            }

            plugin.getCasinoManager().addChips(target, amount);
            sender.sendMessage("§aВыдано §e" + amount + " §aфишек игроку §e" + target.getName() + "§a.");
            target.sendMessage("§aТебе выдали §e" + amount + " §aфишек.");
            return true;
        }

        if (!(sender instanceof Player)) {
            sender.sendMessage("Эту команду может использовать только игрок.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length >= 2 && args[0].equalsIgnoreCase("buychips")) {
            int amount;

            try {
                amount = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage("§cУкажи корректное число фишек.");
                return true;
            }

            if (amount <= 0) {
                player.sendMessage("§cКоличество фишек должно быть больше 0.");
                return true;
            }

            if (plugin.getCasinoManager().buyChips(player, amount)) {
                player.sendMessage("§aТы купил(а) §e" + amount + " §aфишек!");
            } else {
                player.sendMessage("§cНе удалось купить фишки.");
            }
            return true;
        }

        openMainMenu(player);
        return true;
    }

    public void openMainMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "§2Казино");

        ItemStack glass = createItem(Material.BLACK_STAINED_GLASS_PANE, " ");

        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, glass);
        }

        ItemStack balance = createItem(
                Material.GOLD_INGOT,
                "§6Баланс",
                "§7У тебя: §e" + plugin.getCasinoManager().formatAmount(plugin.getCasinoManager().getBalance(player))
        );

        ItemStack simpleGame = createItem(
                Material.EMERALD,
                "§aОбычная игра",
                "§7Стоимость: §e" + plugin.getCasinoManager().formatAmount(plugin.getConfig().getDouble("simple-game.cost", 10)),
                "§7Нажми, чтобы сыграть"
        );

        ItemStack slots = createItem(
                Material.DIAMOND,
                "§bСлоты",
                "§7Стоимость: §e" + plugin.getCasinoManager().formatAmount(plugin.getConfig().getDouble("slots.cost", 25)),
                "§7Нажми, чтобы открыть слот-машину"
        );

        ItemStack roulette = createItem(
                Material.SUNFLOWER,
                "§eРулетка",
                "§7Стоимость: §e" + plugin.getCasinoManager().formatAmount(plugin.getConfig().getDouble("roulette.cost", 20)),
                "§7Ставка на цвет",
                "§7Нажми, чтобы открыть рулетку"
        );

        ItemStack exchange;
        if (plugin.getCasinoManager().canUseExchange()) {
            exchange = createItem(
                    Material.CHEST,
                    "§6Обменник фишек",
                    "§7Купить фишки за деньги",
                    "§7Продать фишки за деньги"
            );
        } else if (plugin.getCasinoManager().isMoneyMode()) {
            exchange = createItem(
                    Material.BARRIER,
                    "§cОбменник недоступен",
                    "§7Сейчас включён режим игры за деньги"
            );
        } else {
            exchange = createItem(
                    Material.BARRIER,
                    "§cОбменник недоступен",
                    "§7Нужен Vault и плагин экономики"
            );
        }

        inv.setItem(10, balance);
        inv.setItem(12, simpleGame);
        inv.setItem(14, slots);
        inv.setItem(16, roulette);
        inv.setItem(22, exchange);

        player.openInventory(inv);
    }

    public void openSlotsMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "§1Слоты");

        ItemStack glass = createItem(Material.GRAY_STAINED_GLASS_PANE, " ");

        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, glass);
        }

        inv.setItem(11, new ItemStack(Material.GOLD_INGOT));
        inv.setItem(13, new ItemStack(Material.GOLD_INGOT));
        inv.setItem(15, new ItemStack(Material.GOLD_INGOT));

        ItemStack spin = createItem(
                Material.EMERALD_BLOCK,
                "§aКрутить",
                "§7Стоимость: §e" + plugin.getCasinoManager().formatAmount(plugin.getConfig().getDouble("slots.cost", 25))
        );

        ItemStack back = createItem(Material.ARROW, "§cНазад");

        inv.setItem(22, spin);
        inv.setItem(18, back);

        player.openInventory(inv);
    }

    public void openRouletteMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "§4Рулетка");

        ItemStack glass = createItem(Material.GRAY_STAINED_GLASS_PANE, " ");

        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, glass);
        }

        RoulettManager.RouletteColor selected = plugin.getRouletteManager().getSelectedColor(player);

        ItemStack redItem = createColorChoice(
                Material.RED_WOOL,
                "§cКрасный",
                "§7Выбрать ставку на красный",
                selected == RoulettManager.RouletteColor.RED
        );

        ItemStack greenItem = createColorChoice(
                Material.LIME_WOOL,
                "§aЗелёный",
                "§7Редкий цвет, но выше выигрыш",
                selected == RoulettManager.RouletteColor.GREEN
        );

        ItemStack blackItem = createColorChoice(
                Material.BLACK_WOOL,
                "§8Чёрный",
                "§7Выбрать ставку на чёрный",
                selected == RoulettManager.RouletteColor.BLACK
        );

        inv.setItem(11, redItem);
        inv.setItem(13, greenItem);
        inv.setItem(15, blackItem);

        inv.setItem(22, createItem(
                Material.EMERALD_BLOCK,
                "§aКрутить",
                "§7Стоимость: §e" + plugin.getCasinoManager().formatAmount(plugin.getConfig().getDouble("roulette.cost", 20))
        ));

        inv.setItem(18, createItem(Material.ARROW, "§cНазад"));

        player.openInventory(inv);
    }

    public void openExchangeMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, "§6Обменник");

        ItemStack glass = createItem(Material.GRAY_STAINED_GLASS_PANE, " ");

        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, glass);
        }

        double buyPrice = plugin.getConfig().getDouble("exchange.buy-price", 10);
        double sellPrice = plugin.getConfig().getDouble("exchange.sell-price", 7);

        inv.setItem(4, createItem(
                Material.GOLD_INGOT,
                "§6Курс обмена",
                "§7Покупка: §a1 фишка = " + String.format("%.2f$", buyPrice),
                "§7Продажа: §c1 фишка = " + String.format("%.2f$", sellPrice),
                "§7Твои фишки: §e" + plugin.getCasinoManager().getChips(player),
                "§7Твои деньги: §a" + String.format("%.2f$", plugin.getEconomyProvider().getBalance(player))
        ));

        inv.setItem(10, createItem(Material.LIME_DYE, "§aКупить 1 фишку"));
        inv.setItem(11, createItem(Material.LIME_DYE, "§aКупить 10 фишек"));
        inv.setItem(12, createItem(Material.LIME_DYE, "§aКупить 64 фишки"));

        inv.setItem(14, createItem(Material.RED_DYE, "§cПродать 1 фишку"));
        inv.setItem(15, createItem(Material.RED_DYE, "§cПродать 10 фишек"));
        inv.setItem(16, createItem(Material.RED_DYE, "§cПродать все фишки"));

        inv.setItem(22, createItem(Material.ARROW, "§cНазад"));

        player.openInventory(inv);
    }

    private ItemStack createColorChoice(Material material, String name, String lore, boolean selected) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(name);

            if (selected) {
                meta.setLore(Arrays.asList(
                        lore,
                        "§a§lВЫБРАНО"
                ));
                meta.addEnchant(Enchantment.DURABILITY, 1, true);
                meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            } else {
                meta.setLore(Arrays.asList(
                        lore,
                        "§7Нажми для выбора"
                ));
            }

            item.setItemMeta(meta);
        }

        return item;
    }

    private ItemStack createItem(Material material, String name, String... loreLines) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(name);
            if (loreLines.length > 0) {
                meta.setLore(Arrays.asList(loreLines));
            }
            item.setItemMeta(meta);
        }

        return item;
    }
}