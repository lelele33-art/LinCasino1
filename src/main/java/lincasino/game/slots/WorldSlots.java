package lincasino.game.slots;

import lincasino.LinCasino;
import lincasino.casino.BetManager;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;

public class WorldSlots {

    private final LinCasino plugin;
    private final BetManager betManager;
    private final Random random = new Random();

    private final Material[] symbols = {
            Material.DIAMOND,
            Material.GOLD_INGOT,
            Material.EMERALD,
            Material.REDSTONE,
            Material.NETHER_STAR
    };

    public WorldSlots(LinCasino plugin, BetManager betManager) {
        this.plugin = plugin;
        this.betManager = betManager;
    }

    public void startSpin(Player player, SlotsMachine machine, double bet) {

        if (machine.isSpinning()) {

            player.sendMessage("§cАвтомат уже используется.");
            return;
        }

        if (betManager.isPlayerBusy(player)) {

            player.sendMessage("§cТы уже участвуешь в другой игре.");
            return;
        }

        betManager.setPlayerBusy(player, true);

        machine.setSpinning(true);

        ItemFrame frame1 = machine.getFrame1();
        ItemFrame frame2 = machine.getFrame2();
        ItemFrame frame3 = machine.getFrame3();

        if (!frame1.isValid()
                || !frame2.isValid()
                || !frame3.isValid()) {

            machine.setSpinning(false);

            player.sendMessage("§cРамки автомата повреждены.");

            return;
        }

        new BukkitRunnable() {

            int ticks = 0;

            Material final1 = randomSymbol();
            Material final2 = randomSymbol();
            Material final3 = randomSymbol();

            @Override
            public void run() {

                ticks++;

                if (ticks < 40) {
                    frame1.setItem(new ItemStack(randomSymbol()));
                } else {
                    frame1.setItem(new ItemStack(final1));
                }

                if (ticks < 70) {
                    frame2.setItem(new ItemStack(randomSymbol()));
                } else {
                    frame2.setItem(new ItemStack(final2));
                }

                if (ticks < 100) {
                    frame3.setItem(new ItemStack(randomSymbol()));
                } else {
                    frame3.setItem(new ItemStack(final3));
                }

                player.playSound(
                        player.getLocation(),
                        Sound.BLOCK_NOTE_BLOCK_HAT,
                        0.7f,
                        1.1f
                );

                if (ticks >= 100) {

                    checkWin(player, final1, final2, final3, bet);

                    player.playSound(
                            player.getLocation(),
                            Sound.ENTITY_PLAYER_LEVELUP,
                            1f,
                            1f
                    );

                    machine.setSpinning(false);

                    betManager.setPlayerBusy(player, false);

                    cancel();
                }
            }

        }.runTaskTimer(plugin, 0L, 4L);
    }

    private Material randomSymbol() {
        return symbols[random.nextInt(symbols.length)];
    }

    private void checkWin(
            Player player,
            Material m1,
            Material m2,
            Material m3,
            double bet
    ) {

        if (m1 == m2 && m2 == m3) {

            double win = bet * 5;

            plugin.getEconomyProvider().deposit(player, win);

            player.sendMessage(
                    "§6§lДЖЕКПОТ! §aТы выиграл §e" +
                            String.format("%.2f", win) +
                            "$"
            );

            return;
        }

        if (m1 == m2 || m2 == m3 || m1 == m3) {

            double win = bet * 2;

            plugin.getEconomyProvider().deposit(player, win);

            player.sendMessage(
                    "§aНебольшой выигрыш! §f+§e" +
                            String.format("%.2f", win) +
                            "$"
            );

            return;
        }

        player.sendMessage(
                "§cТы проиграл ставку §e" +
                        String.format("%.2f", bet) +
                        "$"
        );
    }
}