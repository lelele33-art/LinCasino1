package lincasino.game.slots;

import lincasino.LinCasino;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.Random;

public class WorldSlots {

    private final LinCasino plugin;
    private final Random random = new Random();

    private final Material[] symbols = {
            Material.DIAMOND,
            Material.GOLD_INGOT,
            Material.EMERALD,
            Material.REDSTONE,
            Material.NETHER_STAR
    };

    public WorldSlots(LinCasino plugin) {
        this.plugin = plugin;
    }

    public void startSpin(Player player,
                          SlotsMachine machine) {

        if (machine.isSpinning()) {

            player.sendMessage("§cАвтомат уже используется.");
            return;
        }

        machine.setSpinning(true);

        ItemFrame frame1 = machine.getFrame1();
        ItemFrame frame2 = machine.getFrame2();
        ItemFrame frame3 = machine.getFrame3();

        new BukkitRunnable() {

            int ticks = 0;

            Material final1 = randomSymbol();
            Material final2 = randomSymbol();
            Material final3 = randomSymbol();

            @Override
            public void run() {

                ticks++;

                if (ticks < 25) {
                    frame1.setItem(new ItemStack(randomSymbol()));
                } else {
                    frame1.setItem(new ItemStack(final1));
                }

                if (ticks < 40) {
                    frame2.setItem(new ItemStack(randomSymbol()));
                } else {
                    frame2.setItem(new ItemStack(final2));
                }

                if (ticks < 55) {
                    frame3.setItem(new ItemStack(randomSymbol()));
                } else {
                    frame3.setItem(new ItemStack(final3));
                }

                player.playSound(
                        player.getLocation(),
                        Sound.BLOCK_NOTE_BLOCK_HAT,
                        0.7f,
                        1.2f
                );

                if (ticks >= 55) {

                    checkWin(player, final1, final2, final3);

                    player.playSound(
                            player.getLocation(),
                            Sound.ENTITY_PLAYER_LEVELUP,
                            1f,
                            1f
                    );

                    machine.setSpinning(false);

                    cancel();
                }
            }

        }.runTaskTimer(plugin, 0L, 2L);
    }

    private Material randomSymbol() {
        return symbols[random.nextInt(symbols.length)];
    }

    private void checkWin(Player player,
                          Material m1,
                          Material m2,
                          Material m3) {

        if (m1 == m2 && m2 == m3) {

            player.sendMessage("§6§lДЖЕКПОТ!");

        } else if (m1 == m2 || m2 == m3 || m1 == m3) {

            player.sendMessage("§aНебольшой выигрыш!");

        } else {

            player.sendMessage("§cТы проиграл.");
        }
    }
}